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
    private double kp = 2/3;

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

        RevHubOrientationOnRobot orientation = new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.UP,
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD
        );
        IMU.Parameters params = new IMU.Parameters(orientation);

        imu.initialize(params);
        imu.resetYaw();

        // odometry
        odo = hardwareMap.get(GoBildaPinpointDriver.class, "odo");
        odo.resetPosAndIMU();
    }

// Add P control to make sure it doesn't fly away
    public void strafe(LinearOpMode opMode, Telemetry tele, double ydest, double maxPower) {
        odo.update();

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
            x = odo.getPosX(DistanceUnit.MM);
            y = odo.getPosY(DistanceUnit.MM);
            tele.addData("X:", x);
            tele.addData("Y:", y);
            tele.update();

            if (Math.abs(xdest - x) <= 20) {
                break;
            }
            opMode.idle();
        }
        stopMotors();
    }

    public void driveForwardp(LinearOpMode opMode, Telemetry tele, double xdest, double power) {
        odo.update();

        double x = odo.getPosition().getX(DistanceUnit.MM);
        double y = odo.getPosition().getY(DistanceUnit.MM);

        double drivePower = Math.abs(power) * Math.signum(xdest - x);

        fl.setPower(drivePower);
        bl.setPower(drivePower);
        fr.setPower(drivePower);
        br.setPower(drivePower);

        while (opMode.opModeIsActive()) {
            odo.update();
            x = odo.getPosX(DistanceUnit.MM);
            y = odo.getPosY(DistanceUnit.MM);
            drivePower = Math.abs(power) * Math.signum(xdest - x) - kp * Math.abs(xdest - x);
            tele.addData("X:", x);
            tele.addData("Y:", y);
            tele.update();

            if (Math.abs(xdest - x) <= 20) {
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
