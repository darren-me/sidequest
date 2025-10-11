package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import com.qualcomm.hardware.bosch.BNO055IMU;

public class BasicAutoFunctions {
    private DcMotor fl, fr, bl, br;
    private BNO055IMU imu;
    private GoBildaPinpointDriver odo;

    // --- Control constants ---
    private static final double KP = 0.004;          // proportional constant for distance
    private static final double MIN_POWER = 0.14;    // minimum motor power
    private static final double MAX_POWER = 0.8;     // maximum motor power
    private static final double HEADING_KP = 0.02;   // correction factor for heading drift

    public BasicAutoFunctions(HardwareMap hardwareMap) {
        // --- Initialize motors ---
        fl = hardwareMap.get(DcMotor.class, "fl");
        fr = hardwareMap.get(DcMotor.class, "fr");
        bl = hardwareMap.get(DcMotor.class, "bl");
        br = hardwareMap.get(DcMotor.class, "br");

        fl.setDirection(DcMotor.Direction.REVERSE);
        bl.setDirection(DcMotor.Direction.REVERSE);
        fr.setDirection(DcMotor.Direction.FORWARD);
        br.setDirection(DcMotor.Direction.FORWARD);

        fl.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        fr.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        bl.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        br.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // odometry
        odo = hardwareMap.get(GoBildaPinpointDriver.class, "odo");
        odo.resetPosAndIMU();

        // imu
        imu = hardwareMap.get(BNO055IMU.class, "imu");
        BNO055IMU.Parameters parameters = new BNO055IMU.Parameters();
        parameters.angleUnit = BNO055IMU.AngleUnit.DEGREES;
        imu.initialize(parameters);
    }


    public void driveForward(LinearOpMode opMode, double distanceMm, double maxPower) {
        odo.update();

        double startX = odo.getPosition().getX(DistanceUnit.MM);
        double startY = odo.getPosition().getY(DistanceUnit.MM);
        double startHeading = odo.getHeading(AngleUnit.DEGREES);

        while (opMode.opModeIsActive()) {
            odo.update();

            double x = odo.getPosition().getX(DistanceUnit.MM);
            double y = odo.getPosition().getY(DistanceUnit.MM);
            double heading = odo.getHeading(AngleUnit.DEGREES);

            double dx = x - startX;
            double dy = y - startY;
            double traveled = Math.hypot(dx, dy);
            double remaining = distanceMm - traveled;

            if ((distanceMm > 0 && remaining <= 0) || (distanceMm < 0 && remaining >= 0)) break;

            double base = KP * Math.abs(remaining);
            base = Math.min(Math.abs(maxPower), Math.max(MIN_POWER, base));
            if (distanceMm < 0) base = -base;

            double headingError = normalizeDeg(heading - startHeading);
            double correction = headingError * HEADING_KP;

            double leftPower = clamp(base - correction, -1, 1);
            double rightPower = clamp(base + correction, -1, 1);

            fl.setPower(leftPower);
            bl.setPower(leftPower);
            fr.setPower(rightPower);
            br.setPower(rightPower);

            opMode.telemetry.addData("Traveled (mm)", "%.1f / %.1f", traveled, distanceMm);
            opMode.telemetry.addData("Heading Err", "%.2f", headingError);
            opMode.telemetry.update();

            opMode.sleep(20);
        }

        stopMotors();
    }

    private void stopMotors() {
        fl.setPower(0);
        fr.setPower(0);
        bl.setPower(0);
        br.setPower(0);
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private double normalizeDeg(double angle) {
        while (angle <= -180) angle += 360;
        while (angle > 180) angle -= 360;
        return angle;
    }
    public void Turn (LinearOpMode opMode, double angle, double speed) {
        double startHeading = imu.getAngularOrientation().firstAngle;
        double targetHeading = startHeading + angle;

        double direction = Math.signum(angle);

        fl.setPower(speed * direction);
        bl.setPower(speed * direction);
        fr.setPower(-speed * direction);
        br.setPower(-speed * direction);

        while (opMode.opModeIsActive()) {
            double currentHeading = imu.getAngularOrientation().firstAngle;
            double remaining = normalizeDeg(targetHeading - currentHeading);

            if (direction > 0) {
                if (remaining <= 0) break;
            } else {
                if (remaining >= 0) break;
            }
            opMode.sleep(10);
        }
        stopMotors();
    }
}
