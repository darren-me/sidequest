package org.firstinspires.ftc.teamcode;

import androidx.annotation.NonNull;

import org.firstinspires.ftc.robotcore.external.navigation.AxesOrder;
import org.firstinspires.ftc.robotcore.external.navigation.AxesReference;
import org.firstinspires.ftc.robotcore.external.navigation.Orientation;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.utility.Intake;
import org.firstinspires.ftc.teamcode.utility.BallTracker;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.utility.PIDFController;

public class RobotFunctions extends HardwareInit {
    public final Intake intake;
    public final BallTracker ballTracker;
    public final BallColorDetection ballColorDetection;
    public final AxonServo axonServo;
    public final PIDFController pidf;

    // PIDFController No touchy if you don't know what you're doing!
    private static final double act_RPM = 312.0;
    private static final double TARGET_RPM = (act_RPM/312.0) * 5600.0 * (4.0/3.0); //(actual rpm)/312 * 5600 * 4/3 ;w; more data points.
    private static final double CPR = 28.0;
    private static final double MAX_RPM = 5600.0;     // No-load RPM.

    // PID coefficients
    public static double kP = 0.0005;
    public static double kI = 0.0;
    public static double kD = 0.00;

    public RobotFunctions(HardwareMap hardwareMap, Telemetry telemetry) {
        super(hardwareMap,telemetry);

        // tracker and i/o functions
        intake = new Intake(hardwareMap,tele);
        ballTracker = new BallTracker(hardwareMap,tele);
        ballColorDetection = new BallColorDetection(hardwareMap);
        axonServo = new AxonServo();
        //PIDFController!
        PIDFController.PIDCoefficients coeff = new PIDFController.PIDCoefficients();
        coeff.kP = kP;
        coeff.kI = kI;
        coeff.kD = kD;

        double kV = 1.0 / MAX_RPM;   // feedforward model
        pidf = new PIDFController(coeff, kV, 0, 0);

        axonServo.initServoAnalog(selector,selectorInfo);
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

    public void beginCollect(LinearOpMode opMode, long timeout) {
        //ballTracker.turnToEmpty();
        intake.setFast();
        intake.startIntake(false);
        double turned = 0;
        long cycles = 0;
        while (turned<=2 && opMode.opModeIsActive()) {
            startMotors(0.2);
            int color = ballColorDetection.getColor(10, 0);
            if (color != 0) {
                ballTracker.intakeElement(color);
                ballTracker.turnRight();
                turned++;
                stopMotors();
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            cycles++;
            tele.addData("Tracked positions:",ballTracker.ballpos);
            tele.addData("Voltage:",selectorInfo.getVoltage());
            tele.update();
        }
        intake.stopMotor();
    }

    public void shoot(LinearOpMode opMode) {
        double prevPos = motor.getCurrentPosition();
        double prevTime = opMode.getRuntime();
        double oldTime = opMode.getRuntime();
        double prevRpm = 0;
        double startTime = opMode.getRuntime();

        while (opMode.opModeIsActive()) {
            if (odo != null) {
                odo.update();
            }

            double newTime = opMode.getRuntime();
            double loopTime = newTime - oldTime;
            double frequency = 1 / loopTime;
            oldTime = newTime;

            //More PIDF
            double currPos = motor.getCurrentPosition();
            double currTime = opMode.getRuntime();

            double deltaPos = currPos - prevPos;
            double deltaTime = currTime - prevTime;
            if (deltaTime <= 0) deltaTime = 0.001;

            // some goofy hack that sets up the average to stabilize more.
            double revolutionsFly = deltaPos / 28;
            double rpm = (revolutionsFly / deltaTime) * 60.0;
            if (prevRpm != 0){
                rpm = (rpm + prevRpm )/2.0;
            }
            prevRpm = rpm;

            pidf.targetVelocity = TARGET_RPM;
            double output = pidf.update(System.nanoTime(), 0.0, rpm);

            // Clamp output
            output = Math.max(-1.0, Math.min(1.0, output));




            // ---------------------------Limelight system implementation
            double currentTime = opMode.getRuntime() - startTime;

            LLResult result = limelight.getLatestResult();

            if (result != null) {
                if (result.isValid()) {
                    Pose3D botpose = result.getBotpose();
                    //telemetry.addData("Botpose", botpose.toString());
                }
            }


            // --------------------------LimeLight Done -----------------------

            double max;

            // Slowdown factor. Increase this number to scale down power sent to motor
            double K = 3.0;
            // Combine the joystick requests for each axis-motion to determine each wheel's power.
            // Set up a variable for each drive wheel to save the power level for telemetry.
            double rotopow = 0;
            double curr = roto.getCurrentPosition();

            double cpr = 383.6; // Get the CPR from motor type
            double revolutions = curr / cpr;

// Convert to degrees
            double angle = revolutions * 360;

// Example: Display the position on the driver station
            // telemetry.addData("Position (ticks)", curr);
            //telemetry.addData("Position (rev)", revolutions);
            //telemetry.addData("Position (degrees)", angle);

            // Normalize the values so no wheel power exceeds 100%.
            // This ensures that the robot maintains the desired motion

            // This is test code:
            //
            // Uncomment the following code to test your motor directions.
            // Each button should make the corresponding motor run FORWARD.
            //   1) First get all the motors to take to correct positions on the robot
            //      by adjusting your Robot Configuration if necessary.
            //   2) Then make sure they run in the correct direction by modifying the
            //      the setDirection() calls above.
            // Once the correct motors move in the correct direction re-comment this code.

//            leftFrontPower  = gamepad1.x ? 1.0 : 0.0;  // X gamepad
//            leftBackPower   = gamepad1.a ? 1 .0 : 0.0;  // A gamepad
//            rightFrontPower = gamepad1.y ? 1.0 : 0.0;  // Y gamepad
//            rightBackPower  = gamepad1.b ? 1.0 : 0.0;  // B gamepad

            // Send calculated power to wheels. Again, K is the slowdown factor
            if (test_magnetic.isPressed()) {
                K = 20;
            } else { // Otherwise, run the motor
                K = 3;
            }
            roto.setPower(rotopow / K);




            assert result != null;
            if (result.getTx() > 6){
                roto.setPower(-0.70/K);
            } else if (result.getTx() < -6){
                roto.setPower(0.70/K);
            }
            else {
                roto.setPower(0.0);
            }

            if (result.getTy() > (-15.5) ) {
                if (result.getTy() > -9) {
                    servoTest.setPosition(0.02);
                    output = 0.7;
                } else {
                    servoTest.setPosition(0.1);
                }
            } else {
                servoTest.setPosition((0.04));
            }

            prevPos = currPos;
            prevTime = currTime;

//            if (gamepad2.aWasPressed() && !aPressed) {
//                // Step 1: start action
//                aPressed = true;
//                waiting = true;
//                delayTimer.reset();
//
//                // first motor command
//                //transfer.setPower(-1);
//                selector.setPower(0.145);
//
//
//            }
//
//            if (waiting) {
//                if (delayTimer.seconds() >= delaySeconds) {
//                    // Step 2: after delay, run next motor command
//                    transfer.setPower(0);
//                    selector.setPower(0);
//                    waiting = false;   // reset for next button press
//                    aPressed = false;
//                }
//            }
//
//
//            if (gamepad2.xWasPressed() && !aPressed) {
//                // Step 1: start action
//                aPressed = true;
//                waiting = true;
//                delayTimer.reset();
//
//                // first motor command
//                transfer.setPower(-1);
//
//                selector.setPower(0.145);
//
//
//            }
//
//            if (waiting) {
//                if (delayTimer.seconds() >= delaySeconds) {
//                    // Step 2: after delay, run next motor command
//                    transfer.setPower(0);
//                    selector.setPower(0);
//                    waiting = false;   // reset for next button press
//                    aPressed = false;
//                }
//            }
//
//            if (gamepad2.yWasPressed()){
//                if (input == true){
//                    IN.setPower(-1);
//                    input = false;
//                } else if (input == false) {
//                    IN.setPower((1));
//                    input = true;
//                }
//            }
            motor.setPower(output);
        }
        motor.setPower(0);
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