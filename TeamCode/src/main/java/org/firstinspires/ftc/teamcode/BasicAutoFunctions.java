package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.hardware.bosch.BNO055IMU;

public class BasicAutoFunctions {

    private DcMotor fl, fr, bl, br;
    private GoBildaPinpointDriver odo;

    // --- Tunable control constants (start here if you need to tweak) ---
    private static final double DRIVE_KP = 0.004;      // P for distance (mm -> power)
    private static final double DRIVE_MIN_POWER = 0.14;
    private static final double DRIVE_MAX_POWER = 0.85;
    private static final double HEADING_KP = 0.02;     // small heading correction while driving

    private static final double TURN_KP = 0.012;       // P for turning (deg -> power)
    private static final double TURN_MIN_POWER = 0.12;
    private static final double TURN_MAX_POWER = 0.7;
    private static final double TURN_TOLERANCE_DEG = 1.5; // finish when within ~1.5 degrees
    public BasicAutoFunctions(HardwareMap hardwareMap) {
        fl = hardwareMap.get(DcMotor.class, "fl");
        fr = hardwareMap.get(DcMotor.class, "fr");
        bl = hardwareMap.get(DcMotor.class, "bl");
        br = hardwareMap.get(DcMotor.class, "br");

        // Adjust directions for your wiring
        fl.setDirection(DcMotor.Direction.REVERSE);
        bl.setDirection(DcMotor.Direction.REVERSE);
        fr.setDirection(DcMotor.Direction.FORWARD);
        br.setDirection(DcMotor.Direction.FORWARD);

        fl.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        bl.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        fr.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        br.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Try to get the GoBilda pinpoint odometry/IMU. if it fails, odo stays null.
        try {
            odo = hardwareMap.get(GoBildaPinpointDriver.class, "odo");
            odo.resetPosAndIMU();
        } catch (Exception e) {
            odo = null;
        }
    }

    // --- public helpers ---
    public boolean isOdoAvailable() {
        return odo != null;
    }

    public void resetOdo() {
        if (odo != null) {
            odo.resetPosAndIMU();
        }
    }

    /**
     * Returns {x_mm, y_mm, heading_deg} (reads odometry & IMU)
     */
    public double[] getPoseMM() {
        if (odo == null) return new double[]{0.0, 0.0, 0.0};
        odo.update();
        Pose2D p = odo.getPosition();
        double x = p.getX(DistanceUnit.MM);
        double y = p.getY(DistanceUnit.MM);
        double h = odo.getHeading(AngleUnit.DEGREES);
        return new double[]{x, y, h};
    }

    // set tank-style motor powers (left, right)
    public void setMotorPowers(double leftPower, double rightPower) {
        fl.setPower(leftPower);
        bl.setPower(leftPower);
        fr.setPower(rightPower);
        br.setPower(rightPower);
    }

    public void stopMotors() {
        setMotorPowers(0.0, 0.0);
    }

    // --- Drive forward using odometry + heading correction ---
    // distanceMm: positive forward
    // maxPower: cap for motor power (0..1)
    public void driveForward(LinearOpMode opMode, double distanceMm, double maxPower) {
        if (odo == null) {
            opMode.telemetry.addLine("ERROR: odometry driver (odo) not found - cannot run closed-loop drive.");
            opMode.telemetry.update();
            return;
        }

        odo.update();
        Pose2D start = odo.getPosition();
        double startX = start.getX(DistanceUnit.MM);
        double startY = start.getY(DistanceUnit.MM);
        double startHeading = odo.getHeading(AngleUnit.DEGREES);

        long loopCount = 0;
        while (opMode.opModeIsActive()) {
            odo.update();
            Pose2D pos = odo.getPosition();
            double dx = pos.getX(DistanceUnit.MM) - startX;
            double dy = pos.getY(DistanceUnit.MM) - startY;
            double traveled = Math.hypot(dx, dy);

            double remaining = distanceMm - traveled;
            if (remaining <= 0.0) break;

            // proportional base power for distance (larger error => more power)
            double base = DRIVE_KP * remaining;
            base = clamp(base, DRIVE_MIN_POWER, Math.min(DRIVE_MAX_POWER, Math.abs(maxPower)));

            // heading correction (try to hold startHeading)
            double currentHeading = odo.getHeading(AngleUnit.DEGREES);
            double headingError = normalizeDeg(currentHeading - startHeading); // positive => robot rotated CCW
            double correction = headingError * HEADING_KP;

            // apply correction: left = base - correction, right = base + correction
            double left = clamp(base - correction, -1.0, 1.0);
            double right = clamp(base + correction, -1.0, 1.0);

            setMotorPowers(left, right);

            // occasional telemetry (not every loop to avoid clogging)
            if ((loopCount++ % 10) == 0) {
                opMode.telemetry.addData("Traveled (mm)", "%.1f / %.1f", traveled, distanceMm);
                opMode.telemetry.addData("HeadingErr", "%.2f", headingError);
                opMode.telemetry.addData("Power L/R", "%.2f / %.2f", left, right);
                opMode.telemetry.update();
            }

            opMode.sleep(20);
        }

        stopMotors();
    }

    public void turn(LinearOpMode opMode, double degrees, double power) {
        BNO055IMU imu;
        imu = opMode.hardwareMap.get(BNO055IMU.class, "imu");

        BNO055IMU.Parameters parameters = new BNO055IMU.Parameters();
        parameters.angleUnit = BNO055IMU.AngleUnit.DEGREES;
        imu.initialize(parameters);

        opMode.sleep(500);

        double startHeading = imu.getAngularOrientation().firstAngle;
        double targetDegrees = degrees;
        double direction = Math.signum(degrees);

        setMotorPowers(-power * direction, power * direction);  // correct left/right orientation

        double rotated = 0;
        double lastHeading = startHeading;
        long startTime = System.currentTimeMillis();
        long timeout = (long) (Math.abs(degrees) * 60 + 2000);  // safety timeout

        while (opMode.opModeIsActive()) {
            double currentHeading = imu.getAngularOrientation().firstAngle;
            double delta = currentHeading - lastHeading;

            if (delta > 180) delta -= 360;
            if (delta < -180) delta += 360;

            rotated += delta;
            lastHeading = currentHeading;

            opMode.telemetry.addData("Heading", "%.1f", currentHeading);
            opMode.telemetry.addData("Rotated", "%.1f", rotated);
            opMode.telemetry.addData("Target", "%.1f", targetDegrees);
            opMode.telemetry.update();

            if (Math.abs(rotated) >= Math.abs(targetDegrees)) break;
            if (System.currentTimeMillis() - startTime > timeout) break;

            opMode.sleep(10);
        }

        stopMotors();
    }



    // --- small helpers ---
    private static double clamp(double v, double lo, double hi) {
        if (v < lo) return lo;
        if (v > hi) return hi;
        return v;
    }

    // normalize angle to (-180, 180]
    private static double normalizeDeg(double a) {
        while (a <= -180.0) a += 360.0;
        while (a > 180.0) a -= 360.0;
        return a;
    }
}
