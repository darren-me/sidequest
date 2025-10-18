package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.RobotCoreLynxController;

public class BasicAutoFunctions {
    private DcMotor fl, fr, bl, br;
    public IMU imu;
    private GoBildaPinpointDriver odo;
/*
    public RobotCore(OpMode opmode) {
        hardwareMap = opmode.hardwareMap;
        robotCoreInstance = this;
    }*/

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

        // imu
        imu = hardwareMap.get(IMU.class, "imu");

        // Choose orientation: (logo up, usb forward is a common mounting)
        RevHubOrientationOnRobot orientation = new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.UP,
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD
        );
        IMU.Parameters params = new IMU.Parameters(orientation);

        // Initialize the IMU (should be stationary during this)
        imu.initialize(params);

        // Optionally: you can reset yaw (heading) baseline
        imu.resetYaw();

        // odometry
        odo = hardwareMap.get(GoBildaPinpointDriver.class, "odo");
        odo.resetPosAndIMU();
    }


    public void strafe(LinearOpMode opMode, Telemetry tele, double ydest, double maxPower) {
        odo.update();
/*
        double startX = odo.getPosX(DistanceUnit.MM);
        double startY = odo.getPosY(DistanceUnit.MM);
        double startHeading = imu.getRobotYawPitchRollAngles().getYaw();
*/

        double x = odo.getPosition().getX(DistanceUnit.MM);
        double y = odo.getPosition().getY(DistanceUnit.MM);
        double power = Math.signum(ydest-odo.getPosition().getY(DistanceUnit.MM)) * maxPower;
        fl.setPower(-power);
        bl.setPower(power);
        fr.setPower(power);
        br.setPower(-power);

        while (true) {
            odo.update();
            x = odo.getPosX(DistanceUnit.MM);
            y = odo.getPosY(DistanceUnit.MM);

            if (Math.abs((ydest-y))<=20) {
                break;
            }
            tele.addData("X:",x);
            tele.addData("Y:",y);
            tele.update();
            //double y = odo.getPosition().getY(DistanceUnit.MM);
            //double direction = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
/*
            double dx = x - startX;
            //double dy = y - startY;
            //double traveled = Math.hypot(dx, dy);
            double remaining = distanceMm - traveled;
*/

        }

        stopMotors();
    }

    public void driveForward(LinearOpMode opMode, Telemetry tele, double xdest, double power) {
        odo.update();

        double x = odo.getPosition().getX(DistanceUnit.MM);
        double y = odo.getPosition().getY(DistanceUnit.MM);

        double drivePower = Math.abs(power) * Math.signum(xdest-x);

        fl.setPower(drivePower);
        bl.setPower(drivePower);
        fr.setPower(drivePower);
        br.setPower(drivePower);

        while (opMode.opModeIsActive()) {
            odo.update();

            // double x = odo.getPosition().getX(DistanceUnit.MM);
            x = odo.getPosX(DistanceUnit.MM);
            y = odo.getPosY(DistanceUnit.MM);
            tele.addData("X:",x);
            tele.addData("Y:",y);
            tele.update();
            /*
            double dx = x - startX;
            double dy = y - startY;
            double traveled = Math.hypot(dx, dy);
            double remaining = distanceMm - traveled;*/

            if (Math.abs(xdest-x) <= 20) {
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
            Thread.sleep(1000); // Sleep for 1 second (1000 milliseconds)
        } catch (InterruptedException e) {
            // Handle the interruption
            Thread.currentThread().interrupt(); // Restore the interrupted status
        }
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
        double startHeading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
        double targetHeading = startHeading + angle;

        double direction = Math.signum(angle);

        fl.setPower(speed * direction);
        bl.setPower(speed * direction);
        fr.setPower(-speed * direction);
        br.setPower(-speed * direction);

        while (opMode.opModeIsActive()) {
            double currentHeading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
            double remaining = normalizeDeg(targetHeading - currentHeading);

            if (direction > 0) {
                if (remaining <= 0) break;
            } else {
                if (remaining >= 0) break;
            }
        }
        stopMotors();
    }
}
