package org.firstinspires.ftc.teamcode;

import org.firstinspires.ftc.teamcode.utility.tracker;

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
    //public final Servo selector;
    public final IMU imu;
    public final GoBildaPinpointDriver odo;
    public final Telemetry tele;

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
        //selector = hardwareMap.get(Servo.class, "turretservo"); //currently nonexistent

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

    }

    // adjustError function: returns updated values based on parameters error and kp
    public double adjustError(double maxPower, double error, double kp) {
        double p = Math.abs(error) * kp;
        p = Math.min(maxPower, p);
        double minPower = 0.1;
        if (Math.abs(p) < minPower) p = minPower;
        return Math.signum(error) * p;
    }



    public void strafe(LinearOpMode opMode, double ydest, double maxPower) {
        odo.update();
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


    public void driveForward(LinearOpMode opMode, double xdest, double power) {
        odo.update();

        final double kp = 0.01;

        while (opMode.opModeIsActive()) {
            odo.update();
            double x = odo.getPosX(DistanceUnit.MM);
            double y = odo.getPosY(DistanceUnit.MM);
            double error = xdest - x;

            double drivePower = adjustError(power, error, kp);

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

    public void moveToFacingRight(LinearOpMode opMode, double ydest, double xdest, double maxPower) {
        final double kp = 0.01;

        while (opMode.opModeIsActive()) {
            odo.update();
            double x = odo.getPosY(DistanceUnit.MM);
            double y = -odo.getPosX(DistanceUnit.MM);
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
            tele.addData("Error:", Math.hypot(xError,yError));
            tele.update();

            if (Math.hypot(xError, yError) < 10) {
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
    private double normalizeDeg(double angle) {
        while (angle <= -180) angle += 360;
        while (angle > 180) angle -= 360;
        return angle;
    }

    public void Shoot(LinearOpMode opMode) {
        // shoot here (WHY ARE WE STILL NOT DONE HURRY UP HURRY UP)
    }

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
}