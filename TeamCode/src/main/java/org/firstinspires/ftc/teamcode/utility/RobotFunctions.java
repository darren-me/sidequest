package org.firstinspires.ftc.teamcode.utility;

import androidx.annotation.NonNull;

import org.firstinspires.ftc.teamcode.AxonServo;
import org.firstinspires.ftc.teamcode.HardwareInit;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.LimeLight;

public class RobotFunctions extends HardwareInit {
    public final Intake intake;
    public final BallTrackerV2 ballTrackerV2;
    public final BallColorDetection ballColorDetection;
    public final AxonServo axonServo;
    public final PIDFController pidf;
    public final LimeLight ll;

    // PIDFController No touchy if you don't know what you're doing!
    private static final double act_RPM = 312.0;
    private static final double TARGET_RPM = (act_RPM/312.0) * 5600.0 * (4.0/3.0); //(actual rpm)/312 * 5600 * 4/3 ;w; more data points.
    private static final double CPR = 28.0;
    private static final double MAX_RPM = 5600.0;     // No-load RPM.

    // PID coefficients
    public static double kP = 0.0005;
    public static double kI = 0.0;
    public static double kD = 0.00;

    // Drivetrain motor stats (change if needed):
    public static double driveCPR = 384.5;
    public static double driveRPM = 435;

    public static double startVoltage;

    public RobotFunctions(HardwareMap hardwareMap, Telemetry telemetry) {
        super(hardwareMap,telemetry);

        // tracker and i/o functions
        intake = new Intake(hardwareMap,tele);
        ballTrackerV2 = new BallTrackerV2(hardwareMap,tele);
        ballColorDetection = new BallColorDetection(hardwareMap);
        axonServo = new AxonServo();
        ll = new LimeLight(limelight,telemetry);
        //PIDFController!
        PIDFController.PIDCoefficients coeff = new PIDFController.PIDCoefficients();
        coeff.kP = kP;
        coeff.kI = kI;
        coeff.kD = kD;

        double kV = 1.0 / MAX_RPM;   // feedforward model
        pidf = new PIDFController(coeff, kV, 0, 0);

        startVoltage = voltageSensor.getVoltage();

    }

    // adjustError: returns updated values based on parameters error and kp
    public double adjustError(double maxPower, double error, double kp) {
        double p = Math.abs(error) * kp;
        p = Math.min(maxPower, p);
        double minPower = 0.1;
        if ((0.005 < Math.abs(p)) && (Math.abs(p) < minPower)) p = minPower;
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
        fl.setVelocity(0);
        fr.setVelocity(0);
        bl.setVelocity(0);
        br.setVelocity(0);
        try {
            Thread.sleep(150);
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

    public void resetOdo() {
        odo.resetPosAndIMU();
        imu.resetYaw();
    }

    /** Robot moves to xdest, ydest by using adjustError function and motor power.
     *
     * @param opMode Running opmode
     * @param xdest Target x coordinate
     * @param ydest Target y coordinate
     * @param maxPower Maximum power for all motors
     * @param kp Proportional gain for PID controlled movement
     *
     * NOTE this uses MM
     */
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
            bl.setPower((xPower + yPower)*0.95);
            fr.setPower(xPower + yPower);
            br.setPower((xPower - yPower)*0.95);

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

    /** Movement with additional accuracy by using motor rpm/speed with pid.
     *
     * @param opMode Running opmode
     * @param xdest Target x coordinate
     * @param ydest Target y coordinate
     * @param maxVel Maximum RPM for all movement motors
     *
     * NOTE This uses INCHES not MM
     */
    public void moveToV2(@NonNull LinearOpMode opMode, double xdest, double ydest, double maxVel) {
        odo.update();
        double kP = 0.03; // kP is given here, for some reason
        // Also this kP here does not affect motor rotation, for it controls odometry correction
        double maxPower = maxVel / driveRPM; // tells adjustError how fast it can run
        while (opMode.opModeIsActive()) {
            odo.update();
            double x = odo.getPosX(DistanceUnit.INCH);
            double y = odo.getPosY(DistanceUnit.INCH);
            double xError = xdest - x;
            double yError = ydest - y;
            double currentTotalError = Math.abs(Math.hypot(xError, yError));
            double xPower = adjustError(maxPower, xError, kP);
            double yPower = adjustError(maxPower, yError, kP);

//            double dist = Math.hypot(xError, yError);
//            double scale = Math.min(1.0, kP * dist); //corrects by distance, not individual x,y
//
//            double xVel = scale * maxVel * (xError / dist); //uses fraction
//            double yVel = scale * maxVel * (yError / dist);
            // need to adjust rpm error AND distance error

            // Setting motor power assumes all motors are equal speed, but this is impossible
            // Multiply motor power by maxVel to get wanted velocity (if all motors were equal)
            // This way, you can correct by odometry and move with more accuracy
            double xVel = xPower * maxVel * driveCPR / 60; // velocity (ticks) is adjustError * max ticks
            double yVel = yPower * maxVel * driveCPR / 60;
            fl.setVelocity(xVel - yVel);
            bl.setVelocity(xVel + yVel);
            fr.setVelocity(xVel + yVel);
            br.setVelocity(xVel - yVel);

            tele.addData("Robot actual location x:", x);
            tele.addData("Robot actual location y:", y);
            tele.update();

            if (currentTotalError < 1.5) {
                tele.addData("The robot x SHOULD be at", xdest);
                tele.addData("The  robot y SHOULD be at", ydest);
                tele.addData("Robot actual location x:", x);
                tele.addData("Robot actual location y:", y);
                tele.update();
                break;
            }
        }
        stopMotors();
    }

    // normalizeDeg: Returns the adjusted angle so the value is usable
    private double normalizeDeg(double angle) {
        while (angle <= -180) angle += 360;
        while (angle > 180) angle -= 360;
        return angle;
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

    /** TurnTo: turns to angle instead of turning angle degrees.
     *
     * @param opMode running opmode
     * @param angle target angle
     * @param maxPower maximum power for movement motors
     */
    public void TurnTo(LinearOpMode opMode, double angle, double maxPower) {
        final double kp = 0.04;

        angle = normalizeDeg(angle);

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

    /** TurnTo: turns to angle instead of turning angle degrees.
     *
     * @param opMode running opmode
     * @param angle target angle
     * @param maxRPM maximum rpm for motor spin
     */
    public void TurnToV2(LinearOpMode opMode, double angle, int maxRPM) {
        final double kp = 0.02;

        angle = normalizeDeg(angle);
        double maxPower = maxRPM / driveRPM;

        while (opMode.opModeIsActive()) {
            double currentHeading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
            double remaining = normalizeDeg(angle - currentHeading);
            double power = adjustError(maxPower, remaining, kp);

            double velocity = power * maxRPM * driveCPR / 60;
            fl.setVelocity(-velocity);
            bl.setVelocity(-velocity);
            fr.setVelocity(velocity);
            br.setVelocity(velocity);

            tele.addData("Velocity",velocity);

            if (Math.abs(remaining) < 0.5) {
                break;
            }

            tele.addData("Yaw:", currentHeading);
            tele.update();
        }
        stopMotors();
    }

//    public void beginCollect(LinearOpMode opMode, long timeout) {
//        intake.setFast();
//        intake.startIntake(false);
//        ballTrackerV2.turnToStartIntake();
//        double turned = 0;
//        double start = opMode.getRuntime();
//        while (turned<=2 && opMode.opModeIsActive() && (opMode.getRuntime() - start < timeout)) {
//            startMotors(0.3);
//            int color = ballColorDetection.getColor(1);
//            if (color != 0) {
//                turned++;
//                stopMotors();
//                ballTrackerV2.turnToNextIntake();
//            }
//            tele.update();
//        }
//        intake.stopMotor();
//    }

    public double calculateRPM(DcMotor motor, OpMode opMode, double cPr) {
        // Take the motor with encoder and get deltas to calculate rpm, with regard to counts/rev
        double prevPos = motor.getCurrentPosition();
        double prevTime = opMode.getRuntime();

        double currPos = motor.getCurrentPosition();
        double currTime = opMode.getRuntime();

        double deltaPos = currPos - prevPos;
        double deltaTime = currTime - prevTime;
        if (deltaTime <= 0) deltaTime = 0.001;

        double revolutionsFly = deltaPos / cPr;
        return (revolutionsFly / deltaTime) * 60.0;
    }

    public double prepareShoot(LinearOpMode opMode) {
//        double prevPos = motor.getCurrentPosition();
//        double prevTime = opMode.getRuntime();
//        double prevRpm = 0;
//        double rpm = prevRpm;
//        double output = 0;
//        double target = 5500; // test 300 9100, current equation bounds 4900 5600
////        LLResult result = limelight.getLatestResult();
//
//        while (opMode.opModeIsActive() && (rpm<(target) || (result.getTx() > 3 || result.getTx() < -3))) {
//            if (odo != null) {
//                odo.update();
//            }
//            //More PIDF
//            double currPos = motor.getCurrentPosition();
//            double currTime = opMode.getRuntime();
//
//            double deltaPos = currPos - prevPos;
//            double deltaTime = currTime - prevTime;
//            if (deltaTime <= 0) deltaTime = 0.001;
//
//            // some goofy hack that sets up the average to stabilize more.
//            double revolutionsFly = deltaPos / CPR;
//            rpm = (revolutionsFly / deltaTime) * 60.0;
//            if (prevRpm != 0){
//                rpm = (rpm + prevRpm )/2.0;
//            }
//            prevRpm = rpm;
//
//            pidf.targetVelocity = (act_RPM/312.0) * (target) * (4.0/3.0);
//            output = pidf.update(System.nanoTime(), motor.getCurrentPosition(), rpm);
//
//            output *= 1.15;
//
//            // Clamp output
//            output = Math.max(-1.0, Math.min(1.0, output));
//
//            // ---------------------------Limelight system implementation
//            result = limelight.getLatestResult();
//
//            if (!result.isValid()) {
//                //servoTest.setPosition(0.1);
//            }
////            if (result != null) {
////                if (result.isValid()) {
////                    Pose3D botpose = result.getBotpose();
////                    tele.addData("Botpose", botpose.toString());
////                } else {
////                    tele.addData("Botpose", "invalid");
////                }
////            } else {
////                tele.addData("null? ","yes");
////            }
//            // Uncomment if any problems appear
//
//
//            // --------------------------LimeLight Done -----------------------
//            // Slowdown factor. Increase this number to scale down power sent to motor
//            double K = 3.0;
//            //double rotopow = 0;
//
//            if (test_magnetic.isPressed()) {
//                K = 20;
//            } else { // Otherwise, run the motor
//                K = 4;
//            }
//            //roto.setPower(rotopow / K);
//
//            if (result.getTx() > 3){
//                roto.setPower(-0.70/K);
//            } else if (result.getTx() < -3){
//                roto.setPower(0.70/K);
//            }
//            else {
//                roto.setPower(0.0);
//            }
//
//            prevPos = currPos;
//            prevTime = currTime;
//
//            motor.setPower(output);
//            tele.addData("rpm",rpm);
//            tele.addData("Tx:",result.getTx());
//            tele.addData("Ty:",result.getTy());
//            tele.update();
//        }
//        ballTrackerV2.turnToNextOuttake();
//        roto.setPower(0);
//        return output;
        return 95.3;
    }

    /** NOTE should we turn into thread so it can set velocity constantly
     *  it can maintain RPM while collecting balls, so more efficient shooter
     */
    public void calibrate(LinearOpMode opMode) {
//        LLResult result = limelight.getLatestResult();
//
//        while (opMode.opModeIsActive() && (result.getTx() > 2 || result.getTx() < -2)) {
//
//            // ---------------------------Limelight system implementation
//            result = limelight.getLatestResult();
//
//            // --------------------------LimeLight Done -----------------------
//            // Slowdown factor. Increase this number to scale down power sent to motor
//            double K = 3.0;
//            double rotopow = 0;
//
//            if (test_magnetic.isPressed()) {
//                K = 20;
//            } else { // Otherwise, run the motor
//                K = 4;
//            }
//            roto.setPower(rotopow / K);
//
//            if (result.getTx() > 2){
//                roto.setPower(-0.70/K);
//            } else if (result.getTx() < -2){
//                roto.setPower(0.70/K);
//            }
//            else {
//                roto.setPower(0.0);
//            }
//        }
//        roto.setPower(0);
    }

    public void shootV3blue(LinearOpMode opMode, double shootVel) {
        stopMotors();
        ballTrackerV2.turnToStartOuttake();
        ll.loop();
        while (opMode.opModeIsActive() && (
                motor.getVelocity() < shootVel || // underspeed
                        (ll.txAvgVal > 0 || ll.txAvgVal < -1.6)) // Outside
        ) {
            motor.setVelocity(shootVel + 5);
            ll.loop();
            if (ll.txAvgVal > 0) {
                roto.setPower(-0.11);
            } else if (ll.txAvgVal < -1.6) {
                roto.setPower(0.11);
            } else {
                roto.setPower(0);
            }
            tele.addData("ticks", motor.getVelocity());
            tele.addData("tx",ll.txAvgVal);
            tele.update();
        }
        servoTest.setPosition(0.075);
        for (int i=0; i<3; i++) {
            ll.loop();
            roto.setPower(0);
            if (i!=0) {
                ballTrackerV2.turnToNextOuttake();
            }
            transfer.setPower(-1);
            tele.addData("shoot ticks", motor.getVelocity());
            tele.addData("shoot tx",ll.txAvgVal);
            tele.update();
            opMode.sleep(350);
            transfer.setPower(0);
            servoTest.setPosition(0.085);
        }
    }

    public void shootV3red(LinearOpMode opMode, double shootVel) {
        stopMotors();
        ballTrackerV2.turnToStartOuttake();
        ll.loop();
        while (opMode.opModeIsActive() && (
                motor.getVelocity() < shootVel || // underspeed
                        (ll.txAvgVal > 0 || ll.txAvgVal < -1.6)) // Outside
        ) {
            motor.setVelocity(shootVel + 5);
            ll.loop();
            if (ll.txAvgVal > 0) {
                roto.setPower(-0.11);
            } else if (ll.txAvgVal < -1.6) {
                roto.setPower(0.11);
            } else {
                roto.setPower(0);
            }
            tele.addData("ticks", motor.getVelocity());
            tele.addData("tx",ll.txAvgVal);
            tele.update();
        }
        servoTest.setPosition(0.075);
        for (int i=0; i<3; i++) {
            ll.loop();
            roto.setPower(0);
            if (i!=0) {
                ballTrackerV2.turnToNextOuttake();
            }
            transfer.setPower(-1);
            tele.addData("shoot ticks", motor.getVelocity());
            tele.addData("shoot tx",ll.txAvgVal);
            tele.update();
            opMode.sleep(375);
            transfer.setPower(0);
            servoTest.setPosition(0.085);
        }
    }

    /**use for far shoot
     *
     * @param opMode opMode
     * @param shootVel target velocity
     */
    public void shootV2blue(LinearOpMode opMode, double shootVel) { // this is just far shoot now
        stopMotors();
        ballTrackerV2.turnToStartOuttake();
        ll.loop();
        for (int i=0; i<3; i++) {
            while (opMode.opModeIsActive() && (
                    motor.getVelocity() < shootVel || // underspeed
                            (ll.txAvgVal > 0.3 || ll.txAvgVal < -0.2)) // Outside
            ) {
                motor.setVelocity(shootVel + 5);
                ll.loop();
                if (ll.txAvgVal > 0.3) {
                    roto.setPower(-0.09);
                } else if (ll.txAvgVal < -0.2) {
                    roto.setPower(0.09);
                } else {
                    roto.setPower(0);
                }
                tele.addData("ticks", motor.getVelocity());
                tele.addData("tx",ll.txAvgVal);
                tele.update();
            }
            ll.loop();
            roto.setPower(0);
            if (i!=0) {
                ballTrackerV2.turnToNextOuttake();
            }
            transfer.setPower(-1);
            tele.addData("shoot ticks", motor.getVelocity());
            tele.addData("shoot tx",ll.txAvgVal);
            tele.update();
            opMode.sleep(800);
            transfer.setPower(0);
        }
    }

    /**use for far shoot
     *
     * @param opMode opMode
     * @param shootVel target velocity
     */
    public void shootV2red(LinearOpMode opMode, double shootVel) { // this is just far shoot now
        stopMotors();
        ballTrackerV2.turnToStartOuttake();
        ll.loop();
        for (int i=0; i<3; i++) {
            while (opMode.opModeIsActive() && (
                    motor.getVelocity() < shootVel || // underspeed
                            (ll.txAvgVal > 3 || ll.txAvgVal < 2.4)) // Outside
            ) {
                motor.setVelocity(shootVel + 5);
                ll.loop();
                if (ll.txAvgVal > 0.3) {
                    roto.setPower(-0.09);
                } else if (ll.txAvgVal < -0.3) {
                    roto.setPower(0.09);
                } else {
                    roto.setPower(0);
                }
                tele.addData("ticks", motor.getVelocity());
                tele.addData("tx",ll.txAvgVal);
                tele.update();
            }
            ll.loop();
            roto.setPower(0);
            if (i!=0) {
                ballTrackerV2.turnToNextOuttake();
            }
            transfer.setPower(-1);
            tele.addData("shoot ticks", motor.getVelocity());
            tele.addData("shoot tx",ll.txAvgVal);
            tele.update();
            opMode.sleep(800);
            transfer.setPower(0);
        }
    }

    public void shoot(LinearOpMode opMode, int[] order) {
        if (order.length != 0) { // empty order means shoot whatever is available
            for (int color : order) {
                motor.setPower(prepareShoot(opMode));
                ballTrackerV2.turnToColor(color);
                transfer.setPower(-1);
                ballTrackerV2.outtakeElement(color);
                try {
                    Thread.sleep(400);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                transfer.setPower(0);
            }
            transfer.setPower(0);
        } else {
            for (int i = 0; i < 3; i++) {
                motor.setPower(prepareShoot(opMode));
                transfer.setPower(-1);
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                transfer.setPower(0);
            }
        }
        motor.setPower(0.7);
    }

// Shoot with adjustable rpm target for long/short range
    public void shootFar(LinearOpMode opMode, int rpmIncrease) {
        for (int i = 0; i < 3; i++) {
            calibrate(opMode);
            motor.setPower(0.98);
            transfer.setPower(-1);
            opMode.sleep(800);
            ballTrackerV2.turnToNextOuttake();
            opMode.sleep(600);
            transfer.setPower(0);
        }
        //motor.setPower(0);
    }
}