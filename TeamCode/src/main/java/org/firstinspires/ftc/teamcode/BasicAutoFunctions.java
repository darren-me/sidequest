package org.firstinspires.ftc.teamcode;

import org.firstinspires.ftc.teamcode.utility.Intake;
import org.firstinspires.ftc.teamcode.utility.BallTracker;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

import com.qualcomm.robotcore.hardware.IMU;

public class BasicAutoFunctions {
    // hardware initialization
    private final DcMotor fl, fr, bl, br;
    public final Servo selector;
    public final IMU imu;
    public final GoBildaPinpointDriver odo;
    public final Telemetry tele;
    public final Intake intake;
    public final BallTracker ballTracker;

    public BasicAutoFunctions(HardwareMap hardwareMap, Telemetry telemetry) {
        // motor mapping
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

        // non-drivetrain motors and servos
        selector = hardwareMap.get(Servo.class, "selector");
        selector.scaleRange(0.2,0.8);

        // imu
        imu = hardwareMap.get(IMU.class, "imu");

        RevHubOrientationOnRobot.LogoFacingDirection logoDirection = RevHubOrientationOnRobot.LogoFacingDirection.UP;
        RevHubOrientationOnRobot.UsbFacingDirection usbDirection = RevHubOrientationOnRobot.UsbFacingDirection.RIGHT;
        RevHubOrientationOnRobot orientationOnRobot = new RevHubOrientationOnRobot(logoDirection, usbDirection);

        IMU.Parameters parameters = new IMU.Parameters(orientationOnRobot);

        imu.initialize(parameters);
        imu.resetYaw();

        // odometry
        odo = hardwareMap.get(GoBildaPinpointDriver.class, "odo");
        odo.resetPosAndIMU();

        // telemetry
        tele = telemetry;

        // tracker and i/o functions
        intake = new Intake(hardwareMap,tele);
        ballTracker = new BallTracker(hardwareMap,tele);
    }

    // adjustError: returns updated values based on parameters error and kp
    public double adjustError(double maxPower, double error, double kp) {
        double p = Math.abs(error) * kp;
        p = Math.min(maxPower, p);
        double minPower = 0.1;
        if (Math.abs(p) < minPower) p = minPower;
        return Math.signum(error) * p;
    }


    // strafe: robot strafes left/right until it reaches ydest, uses maxPower and adjustError
    // to calculate motor power
    public void strafe(LinearOpMode opMode, double ydest, double maxPower) {
        odo.update();
        // adjust as needed, might have to make kp a parameter for movement functions
        final double kp = 0.005;

        while (opMode.opModeIsActive()) {

            odo.update();
            double x = odo.getPosX(DistanceUnit.MM);
            double y = odo.getPosY(DistanceUnit.MM);
            double error = ydest - y;

            double power = adjustError(maxPower, error, kp);

            fl.setPower(-power);
            bl.setPower(power);
            fr.setPower(power);
            br.setPower(-power);

            if (Math.abs(error) <= 10) {
                break;
            }

            tele.addData("X:", x);
            tele.addData("Y:", y);
            tele.addData("Error:", error);
            tele.addData("Power:", power);
            tele.update();

            opMode.idle();
        }

        stopMotors();
    }

    // driveForward: robot drives forward until it reaches xdest, uses maxPower and adjustError
    // to calculate motor power
    public void driveForward(LinearOpMode opMode, double xdest, double maxPower) {
        odo.update();

        final double kp = 0.01;

        while (opMode.opModeIsActive()) {
            odo.update();
            double x = odo.getPosX(DistanceUnit.MM);
            double y = odo.getPosY(DistanceUnit.MM);
            double error = xdest - x;

            double drivePower = adjustError(maxPower, error, kp);

            tele.addData("X:", x);
            tele.addData("Y:", y);
            tele.addData("Error:", error);
            tele.addData("Power:", drivePower);
            tele.update();

            fl.setPower(drivePower);
            bl.setPower(drivePower);
            fr.setPower(drivePower);
            br.setPower(drivePower);

            if (Math.abs(error) <= 10) {
                break;
            }
            opMode.idle();
        }
        stopMotors();
    }

    // stopMotors: stops all motors, then waits for a small amount of time so it loses some
    // momentum
    private void stopMotors() {
        fl.setPower(0);
        fr.setPower(0);
        bl.setPower(0);
        br.setPower(0);
        try {
            Thread.sleep(150);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // moveTo: robot moves to xdest, ydest by using adjustError function
    public void moveTo(LinearOpMode opMode, double xdest, double ydest, double maxPower, double kp) {
        while (opMode.opModeIsActive()) {
            odo.update();
            double x = odo.getPosX(DistanceUnit.MM);
            double y = odo.getPosY(DistanceUnit.MM);
            double xError = xdest - x;
            double yError = ydest - y;
            double xPower = adjustError(maxPower, xError, kp * 0.2);
            double yPower = adjustError(maxPower, yError, kp * 0.2);

            fl.setPower(xPower - yPower);
            bl.setPower(xPower + yPower);
            fr.setPower(xPower + yPower);
            br.setPower(xPower - yPower);

            tele.addData("X:", Math.round(x));
            tele.addData("Y:", Math.round(y));
            tele.update();

            if (Math.abs(Math.hypot(xError, yError)) < 10) {
                tele.addData("The robot x SHOULD be at", xdest);
                tele.addData("The robot y SHOULD be at", ydest);
                tele.addData("Robot actual location x:", x);
                tele.addData("Robot actual location y:", y);
                tele.update();
                break;
            }
        }
        stopMotors();
    }

    // we gotta figure this out later
//    public void moveToFacingRight(LinearOpMode opMode, double ydest, double xdest, double maxPower) {
//        final double kp = 0.01;
//
//        while (opMode.opModeIsActive()) {
//            odo.update();
//            double x = odo.getPosY(DistanceUnit.MM);
//            double y = -odo.getPosX(DistanceUnit.MM);
//            double xError = xdest - x;
//            double yError = ydest - y;
//            double xPower = adjustError(maxPower, xError, kp * 0.2);
//            double yPower = adjustError(maxPower, yError, kp * 0.2);
//
//            fl.setPower(xPower - yPower);
//            bl.setPower(xPower + yPower);
//            fr.setPower(xPower + yPower);
//            br.setPower(xPower - yPower);
//
//            tele.addData("X:", Math.round(x));
//            tele.addData("Y:", Math.round(y));
//            tele.addData("Error:", Math.hypot(xError,yError));
//            tele.update();
//
//            if (Math.hypot(xError, yError) < 10) {
//                tele.addData("The robot x SHOULD be at", xdest);
//                tele.addData("The robot y SHOULD be at", ydest);
//                tele.addData("Robot actual location x:", x);
//                tele.addData("Robot actual location y:", y);
//                tele.update();
//                break;
//            }
//        }
//        stopMotors();
//    }

    // normalizeDeg: Returns the adjusted angle so the value is usable
    private double normalizeDeg(double angle) {
        while (angle <= -180) angle += 360;
        while (angle > 180) angle -= 360;
        return angle;
    }

    public void Shoot(LinearOpMode opMode) {
        // shoot here (WHY ARE WE STILL NOT DONE HURRY UP HURRY UP)
    }

    // Turn: turns the robot angle degrees, uses maxPower and adjustError to calculate motor power
    public void Turn(LinearOpMode opMode, double angle, double maxPower) {
        final double kp = 0.025;
        angle = -angle;

        double startHeading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
        double targetHeading = startHeading + angle;

        while (opMode.opModeIsActive()) {
            double currentHeading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
            double remaining = normalizeDeg(targetHeading - currentHeading);
            // this is prob wrong

            double power = adjustError(maxPower, remaining, kp);

            fl.setPower(-power);
            bl.setPower(-power);
            fr.setPower(power);
            br.setPower(power);

            // make this higher and adjust kp if you don't want correction
            if (Math.abs(remaining) < 0.2) {
                break;
            }

            tele.addData("yaw", currentHeading);
            tele.addData("remaining", remaining);
            tele.update();
        }

        stopMotors();
    }

    // TurnTo: turns to angle instead of turning angle degrees, theres like no reason to use the
    // other function now
    public void TurnTo(LinearOpMode opMode, double angle, double maxPower) {
        final double kp = 0.025;

        angle = normalizeDeg(-angle);

        while (opMode.opModeIsActive()) {
            double currentHeading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
            double remaining = normalizeDeg(angle - currentHeading);
            double power = adjustError(maxPower, remaining, kp);

            fl.setPower(-power);
            bl.setPower(-power);
            fr.setPower(power);
            br.setPower(power);

            if (Math.abs(remaining) < 0.2) {
                break;
            }

            tele.addData("Yaw:", currentHeading);
            tele.update();
        }
        stopMotors();
    }

    public void collect(LinearOpMode opMode) {
        ballTracker.turnToEmpty();
        intake.setFast();
        intake.startIntake(true);
        moveTo(opMode, odo.getPosX(DistanceUnit.MM) + 135, odo.getPosY(DistanceUnit.MM), 1, 0.035);
        intake.stopMotor();

    }
    // Makes the servo turn to some place
    // 0 is one extreme, 1 is other extreme of servo movement
    public void testServo(LinearOpMode opmode, double angle) {
        tele.addData("angle:",selector.getPosition());
        tele.update();
        selector.setDirection(Servo.Direction.FORWARD);
        selector.setPosition(angle);
        tele.addData("angle:",selector.getPosition());
        tele.update();
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        selector.setDirection(Servo.Direction.REVERSE);
        selector.setPosition(0);
        tele.addData("angle:",selector.getPosition());
        tele.update();
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}