package org.firstinspires.ftc.teamcode;

import static java.lang.Double.NaN;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.utility.BallColorDetection;
//import org.firstinspires.ftc.teamcode.utility.RobotFunctions;
//import org.firstinspires.ftc.teamcode.utility.BallTrackerV1;
import org.firstinspires.ftc.teamcode.utility.BallTrackerV2;
import org.firstinspires.ftc.teamcode.utility.PIDFController;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.TouchSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

import java.util.ArrayList;
import java.util.List;


@TeleOp(name="peepeepoopoo", group="Linear OpMode")
public class peepeepoopoo extends LinearOpMode {

    ElapsedTime delayTimer = new ElapsedTime();
    ElapsedTime tagTimer = new ElapsedTime();
    private ElapsedTime pauseTimer = new ElapsedTime();
    private boolean pauseActive = false;
    private boolean rotoAdjust = false;

    boolean gameState = true;


    //1-18-26
    boolean shootingAll = false;
    boolean autoIntaking = false;
    int ballsShot = 0;

    double lastFeedVelocity = 1600.0;

    double lastFeedAngle = 0.0;
    ElapsedTime shootTimer = new ElapsedTime();

    ElapsedTime rotoAdjusting = new ElapsedTime();


    private final double PAUSE_DURATION = 0.7; // seconds to pause before running transfer

    private boolean finishingLastShot = false; //I LOVE FUCKING HARDCODING


    boolean tagSeen = false;
    boolean holdSpeed = false;

    private final ElapsedTime runtime = new ElapsedTime();
    //TouchSensor test_magnetic;
    private Servo servoTest;

    private Boolean input = true;
    private DcMotor transfer;

    private DcMotor IN;

    private DcMotor frontLeft;
    private DcMotor frontRight;
    private DcMotor backLeft;
    private DcMotor backRight;

    GoBildaPinpointDriver odo;

    double oldTime = 0;


    // --------------------------------LimeLight Implementation -----------------

    //private Limelight3A limelight;
    private Limelight3A limelight;

    private LimeLight ll;


    //private LimeLight limeLight;
    private final double TIME_WINDOW = 1.0; // seconds
    //private final List<SensorLimelight3A.LLData> window = new ArrayList<>();

    private static class LLData {
        public double x;
        public double y;
        public double distance;
        public double timestamp;

        public LLData(double x, double y, double distance, double timestamp) {
            this.x = x;
            this.y = y;
            this.distance = distance;
            this.timestamp = timestamp;
        }
    }

    TouchSensor test_magnetic;

    // PIDFController No touchy if you don't know what you're doing!
    private static final double act_RPM = 312.0;
    private static final double TARGET_RPM = (act_RPM/312.0) * 5600.0 * (4.0/3.0); //(actual rpm)/312 * 5600 * 4/3 ;w; more data points.
    private static final double CPR = 28.0;
    private static final double MAX_RPM = 6440.0; //5600     // No-load RPM.

    private static double fuck4Balls = 0.7;
    // PID coefficients
    public static double kP = 0.0005;
    public static double kI = 0.0;
    public static double kD = 0.00;

    private PIDFController pidf;

    private Servo selector;
    private DcMotorEx motor;

    //private BallTrackerV1 bt;


    boolean aPressed = false;
    boolean waiting = false;
    double delaySeconds = 0.75;

    double speed = 1457.6143;

    int counter = 0;
    private AxonServo axonServo;

    @Override
    public void runOpMode() {

        BallColorDetection cd = new BallColorDetection(hardwareMap);
        BallTrackerV2 bt = new BallTrackerV2(hardwareMap, telemetry);
        AnalogInput selectorInfo = hardwareMap.get(AnalogInput.class, "selectorInfo");
        motor = hardwareMap.get(DcMotorEx.class, "motorTest");
        IN = hardwareMap.get(DcMotor.class, "intake");
        transfer = hardwareMap.get(DcMotor.class, "transfer");

        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);


        // Initialize the hardware variables. Note that the strings used here must correspond
        // to the names assigned during the robot configuration step on the DS or RC devices.
        DcMotor roto = hardwareMap.get(DcMotor.class, "turretMotor");
        DcMotor transfer = hardwareMap.get(DcMotor.class, "transfer");
        roto.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        test_magnetic = hardwareMap.get(TouchSensor.class, "testDis");
        servoTest = hardwareMap.get(Servo.class, "servoTest");
        selector = hardwareMap.get(Servo.class, "selector");
        //bt = new BallTrackerV1(hardwareMap,telemetry);

        //roto.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        axonServo = new AxonServo();
        //Waypoint1







        // ####################################################################################
        // !!!            IMPORTANT Drive Information. Test your motor directions.          !!!
        // ####################################################################################
        // Most robots need the motors on one side to be reversed to drive forward.
        // The motor reversals shown here are for a "direct drive" robot (the wheels turn the
        // same direction as the motor shaft). If your robot has additional gear reductions or
        // uses a right-angled drive, it's important to ensure that your motors are turning in
        // the correct direction. So, start out with the reversals here, BUT when you first test
        // your robot, push the left joystick forward and observe the direction the wheels turn.
        // Reverse the direction (flip FORWARD <-> REVERSE ) of any wheel that runs backward
        // Keep testing until ALL the wheels move the robot forward when you push the left
        // joystick forward.

        //PIDFController!
        PIDFController.PIDCoefficients coeff = new PIDFController.PIDCoefficients();
        coeff.kP = kP;
        coeff.kI = kI;
        coeff.kD = kD;

        double kV = 1.0 / MAX_RPM;   // feedforward model

        pidf = new PIDFController(coeff, kV, 0, 0);  // kA=0, kStatic=0




        telemetry.addData("Status", "Initialized");



        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        ll = new LimeLight(limelight,telemetry);


        telemetry.addData(">", "Robot Ready. Press Play.");

        /*
        limelight = hardwareMap.get(Limelight3A.class, "limelight");

        telemetry.setMsTransmissionInterval(11);

        limelight.pipelineSwitch(0);


         Starts polling for data.

        limelight.start();

         */

        // Wait for the game to start (driver presses START)
        waitForStart();

        double prevPos = motor.getCurrentPosition();
        double prevTime = getRuntime();
        double prevRpm = 0;

        runtime.reset();



        double zeroed = roto.getCurrentPosition();
        double startTime = getRuntime();
        // run until driver presses STOP


        frontLeft = hardwareMap.get(DcMotor.class, "fl");
        frontRight = hardwareMap.get(DcMotor.class, "fr");
        backLeft = hardwareMap.get(DcMotor.class, "bl");
        backRight = hardwareMap.get(DcMotor.class, "br");

        // Set motor directions
        frontLeft.setDirection(DcMotor.Direction.FORWARD);
        frontRight.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.REVERSE);

        // Only run odometry if available

        try {
            odo = hardwareMap.get(GoBildaPinpointDriver.class, "odo");
            odo.setOffsets(-84.0, -168.0, DistanceUnit.MM);
            odo.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
            odo.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD, GoBildaPinpointDriver.EncoderDirection.FORWARD);
            odo.resetPosAndIMU();




            telemetry.addData("Status", "Initialized");
            telemetry.addData("X offset", odo.getXOffset(DistanceUnit.MM));
            telemetry.addData("Y offset", odo.getYOffset(DistanceUnit.MM));
            telemetry.addData("Device Version", odo.getDeviceVersion());
            telemetry.addData("Heading Scalar", odo.getYawScalar());
        } catch (Exception e) {
            telemetry.addData("Odometry", "Not Found");
        }
        Pose2D startPose = odo.getPosition();



        while (opModeIsActive()) {



            /*
            if (odo != null) {
                odo.update();

                if (gamepad1.a) {
                    odo.resetPosAndIMU();
                }

                if (gamepad1.b) {
                    odo.recalibrateIMU();
                }
            }

             */



            // Calculate motor powers
            // Read joystick values (what the driver wants)
            double rawDrive  = -gamepad1.left_stick_y;   // forward / back on stick
            double rawStrafe =  gamepad1.left_stick_x;   // left / right on stick
            double turn      =  gamepad1.right_stick_x;  // rotation

            // Rotate the movement so code's "front" matches robot's real front,
            // then flip both axes so forward<->backward and left<->right
            double drive  = rawDrive;
            double strafe = rawStrafe;


            double frontLeftPower = drive + strafe + turn;
            double frontRightPower = drive - strafe - turn;
            double backLeftPower = drive - strafe + turn;
            double backRightPower = drive + strafe - turn;

            // Make sure the power doesn't exceed 1
            double maxPower = Math.max(Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower)),
                    Math.max(Math.abs(backLeftPower), Math.abs(backRightPower)));

            if (maxPower > 1.0) {
                frontLeftPower /= maxPower;
                frontRightPower /= maxPower;
                backLeftPower /= maxPower;
                backRightPower /= maxPower;
            }

            frontLeft.setPower(frontLeftPower);
            frontRight.setPower(frontRightPower);
            backLeft.setPower(backLeftPower);
            backRight.setPower(backRightPower);

            double newTime = getRuntime();
            double loopTime = newTime - oldTime;
            double frequency = 1 / loopTime;
            oldTime = newTime;

            // Display on driver hub
            telemetry.addData("Drive", "%.2f", drive);
            telemetry.addData("Strafe", "%.2f", strafe);
            telemetry.addData("Turn", "%.2f", turn);
            telemetry.addData("FL Power", "%.2f", frontLeftPower);
            telemetry.addData("FR Power", "%.2f", frontRightPower);
            telemetry.addData("BL Power", "%.2f", backLeftPower);
            telemetry.addData("BR Power", "%.2f", backRightPower);


            if (odo != null) {
                odo.update();
                Pose2D currentPose = odo.getPosition();
                double dx = currentPose.getX(DistanceUnit.MM)
                        - startPose.getX(DistanceUnit.MM);

                double dy = currentPose.getY(DistanceUnit.MM)
                        - startPose.getY(DistanceUnit.MM);

                double distanceFromStartMM = Math.hypot(dx, dy);
                double distanceFromStartIn = distanceFromStartMM / 25.4;



                telemetry.addData("DistanceInches", distanceFromStartIn);

            }



            // telemetry.addData("Loop Frequency", "%.1f Hz", frequency);





            //More PIDF
            double currPos = motor.getCurrentPosition();
            double currTime = getRuntime();

            double deltaPos = currPos - prevPos;
            double deltaTime = currTime - prevTime;
            if (deltaTime <= 0) deltaTime = 0.001;

            // some goofy hack that sets up the average to stabilize more.
            double revolutionsFly = deltaPos / CPR;
            double rpm = (revolutionsFly / deltaTime) * 60.0;
            if (prevRpm != 0){
                rpm = (rpm + prevRpm )/2.0;
            }
            prevRpm = rpm;

            pidf.targetVelocity = TARGET_RPM;
            double output = pidf.update(System.nanoTime(), motor.getCurrentPosition(), rpm);

            // Clamp output
            output = Math.max(-1.0, Math.min(1.0, output));




            // ---------------------------Limelight system implementation
            double currentTime = getRuntime() - startTime;

            LLResult result = limelight.getLatestResult();
            ll.loop();





            // --------------------------LimeLight Done -----------------------

            double max;

            // Slowdown factor. Increase this number to scale down power sent to motor
            double K = 3.0;

            // POV Mode uses left joystick to go forward & strafe, and right joystick to rotate.
            // Pushing stick forward gives negative value
            double lateralRoto = gamepad2.right_stick_x;

            // Combine the joystick requests for each axis-motion to determine each wheel's power.
            // Set up a variable for each drive wheel to save the power level for telemetry.
            double rotopow = lateralRoto;
            double curr = roto.getCurrentPosition();

            double cpr = 383.6; // Get the CPR from motor type
            double revolutions = curr / cpr;

// Convert to degrees
            double angle = revolutions * 360;




            if (test_magnetic.isPressed()) {
                telemetry.addData("True", "true!");
                K = 20;
            } else { // Otherwise, run the motor
                K = 3;
            }
            roto.setPower(rotopow / K);





            if (ll.txAvgVal > 4.5){
                roto.setPower(-0.50/K);
            } else if (ll.txAvgVal < -4.5){
                roto.setPower(0.50/K);
            }
            else {
                double lateral = gamepad2.left_stick_x;
                roto.setPower(lateral/5);
            }

            telemetry.addData("speed", speed);
            telemetry.addData("angle", servoTest.getPosition());
            if (ll.tyAvgVal > -12.5){
                if (gamepad2.left_stick_y >= 0.5){
                    telemetry.addData("Testing", "REAL");
                    servoTest.setPosition(servoTest.getPosition()-0.005);
                } else if (gamepad2.left_stick_y <= -0.5){
                    servoTest.setPosition(servoTest.getPosition()+0.005);
                }
                /*
                if (result.getTy() > -5){
                    servoTest.setPosition(0.065);
                } else {
                    servoTest.setPosition(0.08);
                }
            } else{
                if (gamepad2.left_stick_y >= 0.5){
                    telemetry.addData("Testing", "REAL");
                    servoTest.setPosition(servoTest.getPosition()-0.005);
                } else if (gamepad2.left_stick_y <= -0.5){
                    servoTest.setPosition(servoTest.getPosition()+0.005);
                }

                 */
            }


            // Show status and motor power in the logging section
            //telemetry.addData("Status", "Run Time: " + runtime.toString());
            //telemetry.addData("Position", "Currpos: " + curr);


            //Final PIDF i almost forgot.
            prevPos = currPos;
            prevTime = currTime;



            //Waypoint2


            if (gamepad2.aWasPressed() && !aPressed) {
                aPressed = true;
                waiting = true;
                delayTimer.reset();

                bt.turnToNextIntake();

            }

            if (waiting) {
                if (delayTimer.seconds() >= delaySeconds) {
                    // Step 2: after delay, run next motor command
                    transfer.setPower(0);

                    aPressed = false;
                    waiting = false;   // reset for next button press

                }
            }

            /*
            if (gamepad2.bWasPressed()){
                bt.turnToStartOuttake();
                delayTimer.reset();
                waiting = true;
                transfer.setPower(-1);
                for (int i = 0; i < 2; i++){
                    bt.turnToNextOuttake();
                }
            }


             */
            if (gamepad2.xWasPressed() && !aPressed) {

                // Step 1: start action

                aPressed = true;
                waiting = true;
                delayTimer.reset();

                // first motor command

                //selector.setPower(0.145);
                bt.ballpos.remove(1);
                bt.ballpos.add(1,0);
                bt.turnToNextOuttake();

                pauseTimer.reset();
                pauseActive = true;

                // Ensure transfer motor is off during pause

                transfer.setPower(0);

            }

            if (pauseActive) {
                if (pauseTimer.seconds() >= PAUSE_DURATION) {
                    transfer.setPower(-1); // feed one ball
                    counter--;
                    pauseActive = false;   // pause over, allow next press
                }
            }

            if (waiting) {
                if (delayTimer.seconds() >= delaySeconds) {
                    // Step 2: after delay, run next motor command
                    transfer.setPower(0);
                    //selector.setPower(0);
                    waiting = false;   // reset for next button press
                    aPressed = false;

                }

            }


            if (gamepad2.dpad_right){
                if (gameState){
                    gameState = false;
                } else{
                    gameState = true;
                }
            }



            //pray to rngesus
            if (gameState) {
                if (result != null && result.isValid() && !Double.isNaN(ll.tyAvgVal)) {
                    if (result.isValid()) {
                        Pose3D botpose = result.getBotpose();
                        telemetry.addData("tx", ll.txAvgVal);
                        telemetry.addData("ty", ll.tyAvgVal);
                        //telemetry.addData("Botpose", botpose.toString());
                    }

                    double targetOffsetAngle_Vertical = ll.tyAvgVal;
                    double limelightLensHeightInches = 9.8;
                    double limelightMountAngleDegrees = 10.0;
                    double goalHeightInches = 29.5;
                    double angleToGoalDegrees = limelightMountAngleDegrees + targetOffsetAngle_Vertical;
                    double angleToGoalRadians = angleToGoalDegrees * (3.14159 / 180.0);
                    double distanceFromLimelightToGoalInches = (goalHeightInches - limelightLensHeightInches) / Math.tan(angleToGoalRadians);
                    telemetry.addData("distanceFromGoal", distanceFromLimelightToGoalInches);
                    telemetry.addData("wtfrick", targetOffsetAngle_Vertical);
                    lastFeedVelocity = (0.000774246*Math.pow(distanceFromLimelightToGoalInches,4)-0.209337*Math.pow(distanceFromLimelightToGoalInches,3)+20.66155*Math.pow(distanceFromLimelightToGoalInches,2)-878.94092*distanceFromLimelightToGoalInches+15341.0551);
                    lastFeedAngle = ((3.38833*0.00000001)*Math.pow(distanceFromLimelightToGoalInches,4)-0.0000118103*Math.pow(distanceFromLimelightToGoalInches,3)+0.00143564*Math.pow(distanceFromLimelightToGoalInches,2)-0.073255*distanceFromLimelightToGoalInches+1.43108);
                    motor.setVelocity(lastFeedVelocity);
                    servoTest.setPosition(lastFeedAngle);


                } else {
                    motor.setVelocity(lastFeedVelocity);
                    servoTest.setPosition(lastFeedAngle);
                }


                if (gamepad2.bWasPressed() && !shootingAll && !autoIntaking) {
                    shootingAll = true;
                    ballsShot = 0;
                    shootTimer.reset();

                    bt.turnToStartOuttake();
                }
                if (shootingAll) {

                    // Run transfer to shoot

                    roto.setPower(0);
                    rotoAdjust = true;
                    rotoAdjusting.reset();

                    transfer.setPower(-1);

                    if (shootTimer.seconds() > 0.35) {
                        transfer.setPower(0);

                        bt.outtakeElementPos(bt.getOuttakePosition()); // mark empty

                        bt.turnToNextOuttake();

                        ballsShot++;
                        shootTimer.reset();

                        if (ballsShot >= 3) {
                            finishingLastShot = true;
                        }
                    }


                    //preedit
                    if (rotoAdjust && rotoAdjusting.seconds() > 0.1){
                        roto.setPower(0.1);
                        rotoAdjust = false;
                    }

                    if (finishingLastShot && shootTimer.seconds() > 0.25) {
                        finishingLastShot = false;
                        shootingAll = false;

                        transfer.setPower(0);

                        bt.turnToStartIntake();

                        // Switch to auto intake
                        autoIntaking = true;
                        IN.setPower(-0.9);
                        bt.setAutoMode(true);
                    }
                }
            } else {

                motor.setVelocity(2200);

                if (gamepad2.bWasPressed() && !aPressed) {

                    // Step 1: start action
                    aPressed = true;

                    pauseActive = true;
                    pauseTimer.reset();

                    // indexing logic
                    bt.ballpos.remove(1);
                    bt.ballpos.add(1, 0);
                    bt.turnToNextOuttake();

                    // Ensure transfer motor is off during pause
                    transfer.setPower(0);
                }

                // Step 2: pause before feeding
                if (pauseActive) {
                    if (pauseTimer.seconds() >= PAUSE_DURATION) {

                        // feed one ball
                        transfer.setPower(-1);
                        counter--;

                        // START shutdown timer AFTER feed starts
                        delayTimer.reset();
                        waiting = true;

                        pauseActive = false;
                    }
                }

                // Step 3: stop feeding after delay
                if (waiting) {
                    if (delayTimer.seconds() >= delaySeconds) {

                        transfer.setPower(0);

                        waiting = false;
                        aPressed = false; // allow next press
                    }
                }

            }
            telemetry.addData("ballsShot", ballsShot);
            if (autoIntaking) {

                bt.updateAutoIntake();



                if (gamepad2.dpad_left){
                //if (bt.isFull()) {
                    autoIntaking = false;
                    bt.setAutoMode(false);
                    //IN.setPower(0);
                }
            }
            telemetry.addData("isFull",bt.isFull());
            if (!shootingAll && !autoIntaking) {
                transfer.setPower(0);
            }

            telemetry.addData("zeros???", bt.wherethefuckisthezero());


            if (gamepad2.yWasPressed()){
                fuck4Balls = fuck4Balls * -1.0;
                IN.setPower(fuck4Balls);
            }




            if (gamepad2.dpadUpWasPressed()){
                servoTest.setPosition(0.0);
            }

            if (gamepad2.dpadDownWasPressed()){
                servoTest.setPosition(0.11);
            }
            if (gamepad2.right_bumper){
                speed += 10;
            }
            if (gamepad2.left_bumper){
                speed -= 10;
            }
            telemetry.addData("Speed", motor.getVelocity());
            telemetry.addData("Servo Pos", servoTest.getPosition());
            telemetry.addData("Selector", selector.getPosition());
            telemetry.update();
        }
        motor.setPower(0);
    }
}

