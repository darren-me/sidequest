package org.firstinspires.ftc.teamcode;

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

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

import java.util.ArrayList;
import java.util.List;


@TeleOp(name="peepeepoopoo", group="Linear OpMode")
public class peepeepoopoo extends LinearOpMode {

    ElapsedTime delayTimer = new ElapsedTime();
    ElapsedTime tagTimer = new ElapsedTime();
    private ElapsedTime pauseTimer = new ElapsedTime();
    private boolean pauseActive = false;
    private final double PAUSE_DURATION = 0.5; // seconds to pause before running transfer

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
    private LimeLight limeLight;
    private final double TIME_WINDOW = 1.0; // seconds
    private final List<SensorLimelight3A.LLData> window = new ArrayList<>();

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
    boolean waitingAuto = false;
    boolean inTurning = false;
    double delaySeconds = 0.75;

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
        test_magnetic = hardwareMap.get(TouchSensor.class, "testDis");
        servoTest = hardwareMap.get(Servo.class, "servoTest");
        selector = hardwareMap.get(Servo.class, "selector");
        //bt = new BallTrackerV1(hardwareMap,telemetry);

        axonServo = new AxonServo();
        boolean intake = false;

        bt.ballpos.clear();
        bt.ballpos.add(0,2);
        bt.ballpos.add(0,2);
        bt.ballpos.add(0,2);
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
        limeLight = new LimeLight(hardwareMap);

        limelight.pipelineSwitch(0);
        limelight.start();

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



        while (opModeIsActive()) {




            if (odo != null) {
                odo.update();

                if (gamepad1.a) {
                    odo.resetPosAndIMU();
                }

                if (gamepad1.b) {
                    odo.recalibrateIMU();
                }
            }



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

            /*
            if (odo != null) {
                Pose2D pos = odo.getPosition();
                String data = String.format(Locale.US, "{X: %.1f, Y: %.1f, H: %.1f}", pos.getX(DistanceUnit.MM), pos.getY(DistanceUnit.MM), pos.getHeading(AngleUnit.DEGREES));
              //  telemetry.addData("Position", data);

                String velocity = String.format(Locale.US,"{XVel: %.1f, YVel: %.1f, HVel: %.1f}", odo.getVelX(DistanceUnit.MM), odo.getVelY(DistanceUnit.MM), odo.getHeadingVelocity(UnnormalizedAngleUnit.DEGREES));
              //  telemetry.addData("Velocity", velocity);

               // telemetry.addData("Status", odo.getDeviceStatus());
               // telemetry.addData("Pinpoint Frequency", odo.getFrequency());
            }

             */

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
            /*
            if (result != null && result.isValid()) {
                List<LLResultTypes.FiducialResult> fiducials = result.getFiducialResults();


                When downloading the robot log data into a .txt file, you should search for fiducials
                and then the terms with x (angle), y (angle), and distance (in inches) should appear


                for (LLResultTypes.FiducialResult fr : fiducials) {
                    double x = fr.getTargetXDegrees();
                    double y = fr.getTargetYDegrees();
                    double distance = limeLight.getDistance(y);

                    window.add(new SensorLimelight3A.LLData(x, y, distance, currentTime));

                    Iterator<SensorLimelight3A.LLData> iter = window.iterator();
                    while (iter.hasNext()) {
                        SensorLimelight3A.LLData d = iter.next();
                        if (currentTime - d.timestamp > TIME_WINDOW) {
                            iter.remove();
                        }
                    }

                    double sumX = 0, sumY = 0, sumDist = 0;
                    for (SensorLimelight3A.LLData d : window) {
                        sumX += d.x;
                        sumY += d.y;
                        sumDist += d.distance;
                    }
                    int n = window.size();
                    double avgX = (n > 0) ? sumX / n : Double.NaN;
                    double avgY = (n > 0) ? sumY / n : Double.NaN;
                    double avgDistance = (n > 0) ? sumDist / n : Double.NaN;

                    RobotLog.d("Limelight Data: Time %.2f, X %.2f, Y %.2f, Distance %.2f", currentTime, avgX, avgY, avgDistance);

                    //telemetry.addData("tx", x);
                   // telemetry.addData("ty", y);
                    //telemetry.addData("Average X: ", avgX);
                    //telemetry.addData("Average Y: ", avgY);
                    //telemetry.addData("Distance", avgDistance);
                }
            } else {
                //telemetry.addData("Limelight", "No valid data");
                RobotLog.d("Limelight,Time %.2f", currentTime);
            }
            */

            if (result != null) {
                if (result.isValid()) {
                    Pose3D botpose = result.getBotpose();
                    telemetry.addData("tx", result.getTx());
                    telemetry.addData("ty", result.getTy());
                    //telemetry.addData("Botpose", botpose.toString());
                }
            }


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
                telemetry.addData("True", "true!");
                K = 20;
            } else { // Otherwise, run the motor
                K = 3;
            }
            roto.setPower(rotopow / K);




            assert result != null;
            if (result.getTx() > 4.5){
                roto.setPower(-0.50/K);
            } else if (result.getTx() < -4.5){
                roto.setPower(0.50/K);
            }
            else {
                double lateral = gamepad2.left_stick_x;

                // Combine the joystick requests for each axis-motion to determine each wheel's power.
                // Set up a variable for each drive wheel to save the power level for telemetry.

                roto.setPower(lateral/5);
            }
            //Goodbye limelight!
            /*
            // Detect AprilTag condition
            boolean tagInRange = result.getTy() > (-15.5);


            if (tagInRange && !tagSeen) {
                tagSeen = true;
                holdSpeed = true;
                tagTimer.reset();   // start the 2-second hold
            }


            if (holdSpeed && tagTimer.seconds() > 2.0) {
                holdSpeed = false;
            }



            if (holdSpeed) {
                // KEEP previous speed for the full 2s
                servoTest.setPosition(0.1);
                output = 1.0;
            } else {
                // Regular AprilTag logic
                if (result.getTy() > -15.5) {
                    if (result.getTy() > -9.5) {
                        servoTest.setPosition(0.01);
                        output = 1.0;
                    } else {
                        servoTest.setPosition(0.1);
                    }
                } else if (result.getTy() < -15.5 && result.getTy() > -21.5) {
                    servoTest.setPosition(0.1);
                }
            }
            */


            if (result.getTy() > -12.5){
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
            }










            // Show status and motor power in the logging section
            //telemetry.addData("Status", "Run Time: " + runtime.toString());
            //telemetry.addData("Position", "Currpos: " + curr);


            //Final PIDF i almost forgot.
            prevPos = currPos;
            prevTime = currTime;



            //Waypoint2
            /*
            //GREENS

            if (gamepad2.aWasPressed()) {
                if (bt.ballpos.get(1) == 2) {
                    waiting = true;
                    delayTimer.reset();
                    transfer.setPower(-1);
                    if (waiting) {
                        if (delayTimer.seconds() >= delaySeconds) {
                            // Step 2: after delay, run next motor command
                            transfer.setPower(0);
                            waiting = false;   // reset for next button press

                        }
                    }
                    bt.outtakeElement();
                } else if (bt.ballpos.get(0) == 2) {
                    bt.turnRight();
                    waiting = true;
                    delayTimer.reset();
                    transfer.setPower(-1);
                    if (waiting) {
                        if (delayTimer.seconds() >= delaySeconds) {
                            // Step 2: after delay, run next motor command
                            transfer.setPower(0);
                            waiting = false;   // reset for next button press

                        }
                    }
                    bt.outtakeElement();
                } else if (bt.ballpos.get(2) == 2) {
                    bt.turnLeft();
                    waiting = true;
                    delayTimer.reset();
                    transfer.setPower(-1);
                    if (waiting) {
                        if (delayTimer.seconds() >= delaySeconds) {
                            // Step 2: after delay, run next motor command
                            transfer.setPower(0);
                            waiting = false;   // reset for next button press

                        }
                    }
                    bt.outtakeElement();
                }
            }
                //Purples
            if (gamepad2.xWasPressed()) {
                if (bt.ballpos.get(1) == 1) {
                    waiting = true;
                    delayTimer.reset();
                    transfer.setPower(-1);
                    if (waiting) {
                        if (delayTimer.seconds() >= delaySeconds) {
                            // Step 2: after delay, run next motor command
                            transfer.setPower(0);
                            waiting = false;   // reset for next button press

                        }
                    }
                    bt.outtakeElement();
                } else if (bt.ballpos.get(0) == 1) {
                    bt.turnRight();
                    waiting = true;
                    delayTimer.reset();
                    transfer.setPower(-1);
                    if (waiting) {
                        if (delayTimer.seconds() >= delaySeconds) {
                            // Step 2: after delay, run next motor command
                            transfer.setPower(0);
                            waiting = false;   // reset for next button press
                        }
                    }
                    bt.outtakeElement();
                } else if (bt.ballpos.get(2) == 1) {
                    bt.turnLeft();
                    waiting = true;
                    delayTimer.reset();
                    transfer.setPower(-1);
                    if (waiting) {
                        if (delayTimer.seconds() >= delaySeconds) {
                            // Step 2: after delay, run next motor command
                            transfer.setPower(0);
                            waiting = false;   // reset for next button press

                        }
                    }
                    bt.outtakeElement();
                }
            }
            */


            if (gamepad2.aWasPressed() && !aPressed) {
                // Step 1: start action
                aPressed = true;
                waiting = true;
                delayTimer.reset();

                // first motor command
                //transfer.setPower(-1);
                //selector.setPower(0.145);
                bt.turnToNextIntake();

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

            if (gamepad2.bWasPressed()){
                bt.turnToStartOuttake();
                delayTimer.reset();
                waiting = true;
                transfer.setPower(-1);
                for (int i = 0; i < 2; i++){
                    bt.turnToNextOuttake();
                }
            }
            motor.setVelocity(10960); //hopefully above 10960 gives us smt
            telemetry.addData("Ballpos0", bt.ballpos.get(0));
            telemetry.addData("Ballpos1", bt.ballpos.get(1));
            telemetry.addData("Ballpos2", bt.ballpos.get(2));
            telemetry.addData("Cd", cd.getColor(1));
            telemetry.addData("checkin", intake);
            telemetry.addData("timer", delayTimer.seconds());
            telemetry.addData("waiting", waiting);
            telemetry.addData("hell", inTurning);

            if (gamepad2.xWasPressed() && !aPressed) {
                //bt.turnToStartOuttake(); whatever
                // Step 1: start action

                aPressed = true;
                waiting = true;
                delayTimer.reset();

                // first motor command

                //selector.setPower(0.145);
                bt.ballpos.remove(1);
                bt.ballpos.add(1,0);
                bt.turnToNextOuttake();
                if (bt.ballpos.get(0) == 0 && bt.ballpos.get(1) == 0 && bt.ballpos.get(2) == 0){
                    intake = true;
                }


                pauseTimer.reset();
                pauseActive = true;

                // Ensure transfer motor is off during pause

                transfer.setPower(0);

                //delayTimer.reset(); whatever
                //waiting = true; whatever
                //transfer.setPower(-1); whatever
                //for (int i = 0; i < 2; i++){ whatever
                //    bt.turnToNextOuttake(); whatever
                //} whatever


            }

            //ts is so fucking confusing
            /*
            if (cd.getColor(2) != 0){
                if (!(bt.ballpos.get(0) != 0 && bt.ballpos.get(1) != 0 && bt.ballpos.get(2) != 0)){
                    bt.ballpos.add(0,cd.getColor(2));
                    bt.turnToNextIntake();
                }
            }
            */


            if (intake){
                if ((cd.getColor(2) == 0) && (!inTurning)) {
                    delayTimer.reset();
                    waitingAuto = true;
                    inTurning = true;


                    //axonServo.servoRotate(selector, selectorInfo, 120, 0.7);

                }
                if (waitingAuto){
                    if (delayTimer.seconds() >= delaySeconds){
                        bt.intakeElement(0, cd.getColor(2));
                        bt.turnToNextIntake();
                        if (bt.ballpos.get(0) != 0 && bt.ballpos.get(1) != 0 && bt.ballpos.get(2) != 0){
                            intake = false;
                        }
                        inTurning = false;
                        waitingAuto = false;

                    }
                }

            }






            if (pauseActive) {
                if (pauseTimer.seconds() >= PAUSE_DURATION) {
                    transfer.setPower(-1); // feed one ball
                    counter--;
                    pauseActive = false;   // pause over, allow next press
                } else {
                    transfer.setPower(0);  // keep motor off during pause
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





            //pray to rngesus
            /*
            if (gamepad2.aWasPressed()){
                transfer.setPower(0);
                selector.setPower(0.4);
                //bt.turnRight();
                transfer.setPower(-1);

            }

             */
            if (gamepad2.yWasPressed()){
                IN.setPower(-0.7);
            }


            if (gamepad2.dpadUpWasPressed()){
                servoTest.setPosition(0.087);
            }

            if (gamepad2.dpadDownWasPressed()){
                servoTest.setPosition(0.01);
            }
            telemetry.addData("Speed", motor.getVelocity());
            telemetry.addData("Servo Pos", servoTest.getPosition());
            telemetry.update();
        }
        motor.setPower(0);
    }
}
