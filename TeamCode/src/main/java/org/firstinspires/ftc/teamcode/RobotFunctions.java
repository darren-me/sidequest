package org.firstinspires.ftc.teamcode;

import androidx.annotation.NonNull;

import org.firstinspires.ftc.robotcore.external.navigation.AxesOrder;
import org.firstinspires.ftc.robotcore.external.navigation.AxesReference;
import org.firstinspires.ftc.robotcore.external.navigation.Orientation;
import org.firstinspires.ftc.teamcode.utility.Intake;
import org.firstinspires.ftc.teamcode.utility.BallTracker;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

public class RobotFunctions extends HardwareInit {
    public final Intake intake;
    public final BallTracker ballTracker;
    public final BallColorDetection ballColorDetection;
    public final AxonServo axonServo;

    public RobotFunctions(HardwareMap hardwareMap, Telemetry telemetry) {
        super(hardwareMap,telemetry);

        // tracker and i/o functions
        intake = new Intake(hardwareMap,tele);
        ballTracker = new BallTracker(hardwareMap,tele);
        ballColorDetection = new BallColorDetection(hardwareMap);
        axonServo = new AxonServo();
    }

    // adjustError: returns updated values based on parameters error and kp
    public double adjustError(double maxPower, double error, double kp) {
        double p = Math.abs(error) * kp;
        p = Math.min(maxPower, p);
        double minPower = 0.15;
        if ((0.03 < Math.abs(p)) && (Math.abs(p) < minPower)) p = minPower;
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
    public void stopMotors() {
        fl.setPower(0);
        fr.setPower(0);
        bl.setPower(0);
        br.setPower(0);
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void startMotors(double power) {
        fl.setPower(power);
        fr.setPower(power);
        bl.setPower(power);
        br.setPower(power);
    }

    // moveTo: robot moves to xdest, ydest by using adjustError function
    public void moveTo(@NonNull LinearOpMode opMode, double xdest, double ydest, double maxPower, double kp) {
        while (opMode.opModeIsActive()) {
            odo.update();
            double x = odo.getPosX(DistanceUnit.MM);
            double y = odo.getPosY(DistanceUnit.MM);
            double xError = xdest - x;
            double yError = ydest - y;
            double xPower = adjustError(maxPower, xError, kp);
            double yPower = adjustError(maxPower, yError, kp);

            fl.setPower(xPower - yPower);
            bl.setPower(xPower + yPower);
            fr.setPower(xPower + yPower);
            br.setPower(xPower - yPower);

            tele.addData("X:", Math.round(x));
            tele.addData("Y:", Math.round(y));
            tele.addData("Yaw:", imu.getRobotYawPitchRollAngles().getYaw());
            tele.addData("Pitch:", imu.getRobotYawPitchRollAngles().getPitch());
            tele.addData("Roll:", imu.getRobotYawPitchRollAngles().getRoll());
            tele.update();

            if (Math.abs(Math.hypot(xError, yError)) < 7) {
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
    // THIS NEEDS IMU UPDATE FOR OLDER IMU TYPE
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
        final double kp = 0.5;

        angle = normalizeDeg(-angle);

        while (opMode.opModeIsActive()) {
            double currentHeading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
            double remaining = normalizeDeg(angle - currentHeading);
            double power = adjustError(maxPower, remaining, kp);

            fl.setPower(-power);
            bl.setPower(-power);
            fr.setPower(power);
            br.setPower(power);

            if (Math.abs(remaining) < 1) {
                break;
            }

            tele.addData("Yaw:", currentHeading);
            tele.update();
        }
        stopMotors();
    }

    public void beginCollect(LinearOpMode opMode, double timeout) {
        ballTracker.turnToEmpty();
        intake.setFast();
        intake.startIntake(false);
        double turned = 0;
        int cycles = 0;
        while (cycles<timeout) {
            startMotors(0.2);
            int color = ballColorDetection.getColor(10, 0);
            if (color != 0 & turned < 2) {
                ballTracker.turnRight();
                ballTracker.intakeElement(color);
                turned++;
            }
            cycles++;
        }
        intake.stopMotor();
    }

    // Makes the crservo turn to some place
    public void testCRServo(LinearOpMode opmode) {
        tele.addData("a","in testcrservo program");
        tele.update();
        selector.setPower(0.5);/*
        while (selectorInfo.getVoltage()<0.2     && opmode.opModeIsActive()) {
            tele.addData("voltage:",selectorInfo.getVoltage());
            tele.update();
        }
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        selector.setPower(-0.5);
        while (selectorInfo.getVoltage()>0.1 && opmode.opModeIsActive()) {
            tele.addData("voltage", selectorInfo.getVoltage());
            tele.update();
        }
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

        }*/
    }
}