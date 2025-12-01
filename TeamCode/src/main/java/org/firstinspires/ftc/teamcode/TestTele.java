package org.firstinspires.ftc.teamcode;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.robotcore.external.navigation.UnnormalizedAngleUnit;
import org.firstinspires.ftc.teamcode.utility.PIDFController;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.TouchSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@TeleOp(name="TestTele", group="Linear OpMode")
public class TestTele extends LinearOpMode {

    ElapsedTime delayTimer = new ElapsedTime();
    private final ElapsedTime runtime = new ElapsedTime();
    private Servo servoTest;

    // ===================== DRIVE SPEED MODES ===========================
    private double baseScale    = 1.0;   // normal
    private double slowScale    = 0.4;   // slow mode
    private double parkScale    = 0.2;   // parking mode
    private double currentScale = 1.0;

    private boolean parkMode = false;

    private boolean lastRB1 = false;    // remembers previous RB state
    private boolean lastLB1 = false;    // remembers previous LB state
    // ======================================================================

    private Boolean input = true;       // for intake toggle (yWasPressed)
    private DcMotor transfer;
    private DcMotor IN;

    private DcMotor frontLeft;
    private DcMotor frontRight;
    private DcMotor backLeft;
    private DcMotor backRight;

    GoBildaPinpointDriver odo;
    double oldTime = 0;

    // ===================== Limelight ================================
    private Limelight3A limelight;
    private LimeLight limeLight;
    private final double TIME_WINDOW = 1.0; // seconds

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

    private final List<LLData> window = new ArrayList<>();

    TouchSensor test_magnetic;

    // ===================== Shooter PIDF =====================================
    private static final double act_RPM = 312.0;
    private static final double TARGET_RPM = (act_RPM/312.0) * 5600.0 * (4.0/3.0);
    private static final double CPR = 28.0;
    private static final double MAX_RPM = 5600.0;     // No-load RPM.

    public static double kP = 0.0005;
    public static double kI = 0.0;
    public static double kD = 0.00;

    private PIDFController pidf;

    private CRServo selector;
    private DcMotor motor;     // shooter flywheel

    boolean aPressed = false;
    boolean waiting = false;
    double delaySeconds = 0.5;

    @Override
    public void runOpMode() {
        // shooter - intake - transfer
        motor = hardwareMap.get(DcMotor.class, "motorTest");
        IN = hardwareMap.get(DcMotor.class, "intake");
        transfer = hardwareMap.get(DcMotor.class, "transfer");

        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // turret - sensors - spindex
        DcMotor roto = hardwareMap.get(DcMotor.class, "turretMotor");
        test_magnetic = hardwareMap.get(TouchSensor.class, "testDis");
        servoTest = hardwareMap.get(Servo.class, "servoTest");   // tilt servo
        selector = hardwareMap.get(CRServo.class, "selector");   // spindex CR servo

        // PIDF setup
        PIDFController.PIDCoefficients coeff = new PIDFController.PIDCoefficients();
        coeff.kP = kP;
        coeff.kI = kI;
        coeff.kD = kD;

        double kV = 1.0 / MAX_RPM;   // feedforward
        pidf = new PIDFController(coeff, kV, 0, 0);  // kA=0, kStatic=0

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        // Limelight init
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limeLight = new LimeLight(hardwareMap);

        limelight.pipelineSwitch(0);
        limelight.start();

        telemetry.addData(">", "Robot Ready. Press Play.");

        // Wait for start
        waitForStart();

        double prevPos = motor.getCurrentPosition();
        double prevTime = getRuntime();
        double prevRpm = 0;

        runtime.reset();

        double startTime = getRuntime();

        // Drive motors
        frontLeft = hardwareMap.get(DcMotor.class, "fl");
        frontRight = hardwareMap.get(DcMotor.class, "fr");
        backLeft = hardwareMap.get(DcMotor.class, "bl");
        backRight = hardwareMap.get(DcMotor.class, "br");

        frontLeft.setDirection(DcMotor.Direction.FORWARD);
        frontRight.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.REVERSE);

        // Odo (if present)
        try {
            odo = hardwareMap.get(GoBildaPinpointDriver.class, "odo");
            odo.setOffsets(-84.0, -168.0, DistanceUnit.MM);
            odo.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
            odo.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD,
                    GoBildaPinpointDriver.EncoderDirection.FORWARD);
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
            }

            // ===================== GAMEPAD 1 - DRIVING =============================

            // RB toggles normal - slow
            if (gamepad1.right_bumper && !lastRB1) {
                baseScale = (baseScale == 1.0) ? slowScale : 1.0;
            }
            lastRB1 = gamepad1.right_bumper;

            // LB toggles parking mode
            if (gamepad1.left_bumper && !lastLB1) {
                parkMode = !parkMode;
            }
            lastLB1 = gamepad1.left_bumper;

            currentScale = parkMode ? parkScale : baseScale;

            // READ JOYSTICKS
            double rawDrive  = -gamepad1.left_stick_y;   // forward / back
            double rawStrafe =  gamepad1.left_stick_x;   // left / right
            double rawTurn   =  gamepad1.right_stick_x;  // rotation

            // DEADZONE ON ALL AXES
            double DEAD = 0.10;
            if (Math.abs(rawDrive)  < DEAD) rawDrive  = 0;
            if (Math.abs(rawStrafe) < DEAD) rawStrafe = 0;
            if (Math.abs(rawTurn)   < DEAD) rawTurn   = 0;

            // REDUCE TURN SENSITIVITY
            double TURN_SCALE = 0.6;      // smaller = slower turning
            double turn = rawTurn * TURN_SCALE;

            // axis swap
            double drive  = -rawStrafe;
            double strafe = -rawDrive;

            double frontLeftPower  = drive + strafe + turn;
            double frontRightPower = drive - strafe - turn;
            double backLeftPower   = drive - strafe + turn;
            double backRightPower  = drive + strafe - turn;

            double maxPower = Math.max(Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower)),
                    Math.max(Math.abs(backLeftPower), Math.abs(backRightPower)));

            if (maxPower > 1.0) {
                frontLeftPower  /= maxPower;
                frontRightPower /= maxPower;
                backLeftPower   /= maxPower;
                backRightPower  /= maxPower;
            }

            // Apply slow/park scaling
            frontLeftPower  *= currentScale;
            frontRightPower *= currentScale;
            backLeftPower   *= currentScale;
            backRightPower  *= currentScale;

            // Send to motors
            frontLeft.setPower(frontLeftPower);
            frontRight.setPower(frontRightPower);
            backLeft.setPower(backLeftPower);
            backRight.setPower(backRightPower);

            telemetry.addData("Drive", "%.2f", drive);
            telemetry.addData("Strafe", "%.2f", strafe);
            telemetry.addData("Turn", "%.2f", turn);
            telemetry.addData("FL Power", "%.2f", frontLeftPower);
            telemetry.addData("FR Power", "%.2f", frontRightPower);
            telemetry.addData("BL Power", "%.2f", backLeftPower);
            telemetry.addData("BR Power", "%.2f", backRightPower);

            // ===================== SHOOTER PIDF ==================================

            double currPos = motor.getCurrentPosition();
            double currTime = getRuntime();

            double deltaPos = currPos - prevPos;
            double deltaTime = currTime - prevTime;
            if (deltaTime <= 0) deltaTime = 0.001;

            double revolutionsFly = deltaPos / CPR;
            double rpm = (revolutionsFly / deltaTime) * 60.0;
            if (prevRpm != 0) {
                rpm = (rpm + prevRpm) / 2.0;
            }
            prevRpm = rpm;

            // Always try to reach TARGET_RPM
            pidf.targetVelocity = TARGET_RPM;
            double output = pidf.update(System.nanoTime(), 0.0, rpm);
            output = Math.max(-1.0, Math.min(1.0, output));   // clamp

            // ===================== Limelight - Turret - Tilt  =====================

            double currentTime = getRuntime() - startTime;
            LLResult result = limelight.getLatestResult();

            if (result != null && result.isValid()) {
                Pose3D botpose = result.getBotpose();
                telemetry.addData("tx", result.getTx());
                telemetry.addData("ty", result.getTy());
                // telemetry.addData("Botpose", botpose.toString());
            } else {
                telemetry.addData("Limelight", "No valid data");
            }

            // Slowdown factor from magnetic sensor
            double K = 3.0;
            if (test_magnetic.isPressed()) {
                telemetry.addData("Magnetic", "True!");
                K = 20.0;
            } else {
                K = 3.0;
            }

            // Manual turret control from right stick
            double lateralRoto = gamepad2.right_stick_x;
            double rotopow = lateralRoto;
            double curr = roto.getCurrentPosition();

            double cprTurret = 383.6;
            double revolutions = curr / cprTurret;
            double angle = revolutions * 360.0;
            // telemetry.addData("Turret angle", angle);

            // basic manual power (will get overridden by auto-aim if tx large)
            roto.setPower(rotopow / K);

            // Auto-aim
            if (result != null) {
                if (result.getTx() > 6) {
                    roto.setPower(-0.70 / K);
                } else if (result.getTx() < -6) {
                    roto.setPower(0.70 / K);
                } else {
                    roto.setPower(0.0);
                }

                // Servo tilt & shooter boost based on ty
                if (result.getTy() > (-15.5)) {
                    if (result.getTy() > -9) {
                        servoTest.setPosition(0.02);
                        output = 0.7;  // bump shooter power like your old code
                    } else {
                        servoTest.setPosition(0.1);
                    }
                } else {
                    servoTest.setPosition(0.04);
                }
            }

            // Manual fine adjust on tilt with left stick Y
            if (gamepad2.left_stick_y >= 0.5) {
                servoTest.setPosition(servoTest.getPosition() - 0.001);
            } else if (gamepad2.left_stick_y <= -0.5) {
                servoTest.setPosition(servoTest.getPosition() + 0.001);
            }

            // ===================== Spindex / transfer ==========================

            if (gamepad2.aWasPressed() && !aPressed) {
                // Step 1: start action
                aPressed = true;
                waiting = true;
                delayTimer.reset();

                // first command: only selector
                selector.setPower(0.145);
            }

            if (gamepad2.xWasPressed() && !aPressed) {
                aPressed = true;
                waiting = true;
                delayTimer.reset();

                // first command: transfer + selector
                transfer.setPower(-1);
                selector.setPower(0.145);
            }

            if (waiting) {
                if (delayTimer.seconds() >= delaySeconds) {
                    // stop after delay
                    transfer.setPower(0);
                    selector.setPower(0);
                    waiting = false;
                    aPressed = false;
                }
            }

            // Intake toggle on gamepad2 Y
            if (gamepad2.yWasPressed()) {
                if (input) {
                    IN.setPower(-1);
                    input = false;
                } else {
                    IN.setPower(1);
                    input = true;
                }
            }

            // Apply shooter power at end of loop
            motor.setPower(output);

            telemetry.update();

            prevPos = currPos;
            prevTime = currTime;
        }

        motor.setPower(0);
    }
}
