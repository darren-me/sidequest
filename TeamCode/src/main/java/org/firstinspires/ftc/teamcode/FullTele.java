package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
// import com.qualcomm.robotcore.hardware.TouchSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.UnnormalizedAngleUnit;

import java.util.Locale;

@TeleOp(name="FullTele", group="Testing")
public class FullTele extends LinearOpMode {
    // Drive motors (from BasicMovement)
    private DcMotor frontLeft;
    private DcMotor frontRight;
    private DcMotor backLeft;
    private DcMotor backRight;

    // Odometry
    GoBildaPinpointDriver odo;
    double oldTime = 0;

    private final ElapsedTime runtime = new ElapsedTime();
    // TouchSensor test_magnetic;
    private Servo servoTest;
    private Limelight3A limelight;

    @Override
    public void runOpMode() {
        // MOTOR MAPPING
        frontLeft  = hardwareMap.get(DcMotor.class, "fl");
        frontRight = hardwareMap.get(DcMotor.class, "fr");
        backLeft   = hardwareMap.get(DcMotor.class, "bl");
        backRight  = hardwareMap.get(DcMotor.class, "br");

        // Turret motor and servo
        DcMotor roto = hardwareMap.get(DcMotor.class, "turretMotor");
        // test_magnetic = hardwareMap.get(TouchSensor.class, "testDis");
        servoTest = hardwareMap.get(Servo.class, "servoTest");

        // MOTOR DIRECTIONS (DRIVE)
        frontLeft.setDirection(DcMotor.Direction.FORWARD);
        frontRight.setDirection(DcMotor.Direction.REVERSE);
        backLeft.setDirection(DcMotor.Direction.FORWARD);
        backRight.setDirection(DcMotor.Direction.REVERSE);

        HardwareInit hardware = new HardwareInit(hardwareMap); // hardware init class init

        telemetry.addLine(hardware.br.getDeviceName()); // sample use

        // ODOMETRY
        try {
            odo = hardwareMap.get(GoBildaPinpointDriver.class, "odo");
            odo.setOffsets(-84.0, -168.0, DistanceUnit.MM);
            odo.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
            odo.setEncoderDirections(
                    GoBildaPinpointDriver.EncoderDirection.FORWARD,
                    GoBildaPinpointDriver.EncoderDirection.FORWARD
            );
            odo.resetPosAndIMU();

            telemetry.addData("Status", "Initialized");
            telemetry.addData("X offset", odo.getXOffset(DistanceUnit.MM));
            telemetry.addData("Y offset", odo.getYOffset(DistanceUnit.MM));
            telemetry.addData("Device Version", odo.getDeviceVersion());
            telemetry.addData("Heading Scalar", odo.getYawScalar());
        } catch (Exception e) {
            telemetry.addData("Odometry", "Not Found");
        }

        // LIMELIGHT
        limelight = hardwareMap.get(Limelight3A.class, "limelight");

        telemetry.setMsTransmissionInterval(11);

        limelight.pipelineSwitch(0);

        // Starts polling for data.
        limelight.start();

        telemetry.update();
        waitForStart();
        resetRuntime();
        runtime.reset();

        double zeroed = roto.getCurrentPosition();

        // MAIN LOOP
        while (opModeIsActive()) {
            // ODOMETRY UPDATE (gamepad1 buttons)
            if (odo != null) {
                odo.update();

                if (gamepad1.a) {
                    odo.resetPosAndIMU();
                }

                if (gamepad1.b) {
                    odo.recalibrateIMU();
                }
            }

            // LIMELIGHT RESULT
            LLResult result = limelight.getLatestResult();
            if (result != null) {
                if (result.isValid()) {
                    Pose3D botpose = result.getBotpose();
                    telemetry.addData("tx", result.getTx());
                    telemetry.addData("ty", result.getTy());
                    telemetry.addData("Botpose", botpose.toString());
                }
            }

            // Slowdown factor for turret
            double K = 3;

            // DRIVE (GAMEPAD 1)
            // Read joystick values (what the driver wants)
            double rawDrive  = -gamepad1.left_stick_y;   // forward / back on stick
            double rawStrafe =  gamepad1.left_stick_x;   // left / right on stick
            double turn      =  gamepad1.right_stick_x;  // rotation

            // Rotate the movement so code's "front" matches robot's real front,
            // then flip both axes so forward<->backward and left<->right
            double drive  = -rawStrafe;
            double strafe = -rawDrive;

            double frontLeftPower  = drive + strafe + turn;
            double frontRightPower = drive - strafe - turn;
            double backLeftPower   = drive - strafe + turn;
            double backRightPower  = drive + strafe - turn;

            // Make sure the power doesn't exceed 1
            double maxPower = Math.max(
                    Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower)),
                    Math.max(Math.abs(backLeftPower), Math.abs(backRightPower))
            );

            if (maxPower > 1.0) {
                frontLeftPower  /= maxPower;
                frontRightPower /= maxPower;
                backLeftPower   /= maxPower;
                backRightPower  /= maxPower;
            }

            frontLeft.setPower(frontLeftPower);
            frontRight.setPower(frontRightPower);
            backLeft.setPower(backLeftPower);
            backRight.setPower(backRightPower);

            // TURRET + SERVO (GAMEPAD 2)

            // lateral control now from gamepad2
            double lateral = gamepad2.left_stick_x;
            double rotopow = lateral;
            double curr = roto.getCurrentPosition();

            double cpr = 383.6; // Get the CPR from motor type
            double revolutions = curr / cpr;

            // Convert to degrees
            double angle = revolutions * 360;

            // Example: Display the position on the driver station
            telemetry.addData("Position (ticks)", curr);
            telemetry.addData("Position (rev)", revolutions);
            telemetry.addData("Position (degrees)", angle);

            if (angle > 900 || angle < -900) {
                K = 14;
            } else {
                K = 3;
            }
            roto.setPower(rotopow / K);

            /*
            if (test_magnetic.isPressed()) {
                K = 14;
            } else { // Otherwise, run the motor
                K = 3;
            }
            roto.setPower(rotopow / K);
            */

            // servo control now from gamepad2
            if (gamepad2.right_stick_y >= 0.5) {
                servoTest.setPosition(servoTest.getPosition() - 0.001);
            } else if (gamepad2.right_stick_y <= -0.5) {
                servoTest.setPosition(servoTest.getPosition() + 0.001);
            }

            // LOOP TIMING (from BasicMovement)
            double newTime = getRuntime();
            double loopTime = newTime - oldTime;
            double frequency = 1 / loopTime;
            oldTime = newTime;

            // TELEMETRY
            // Drive telemetry
            telemetry.addData("Drive", "%.2f", drive);
            telemetry.addData("Strafe", "%.2f", strafe);
            telemetry.addData("Turn", "%.2f", turn);
            telemetry.addData("FL Power", "%.2f", frontLeftPower);
            telemetry.addData("FR Power", "%.2f", frontRightPower);
            telemetry.addData("BL Power", "%.2f", backLeftPower);
            telemetry.addData("BR Power", "%.2f", backRightPower);

            if (odo != null) {
                Pose2D pos = odo.getPosition();
                String data = String.format(
                        Locale.US,
                        "{X: %.1f, Y: %.1f, H: %.1f}",
                        pos.getX(DistanceUnit.MM),
                        pos.getY(DistanceUnit.MM),
                        pos.getHeading(AngleUnit.DEGREES)
                );
                telemetry.addData("Position", data);

                String velocity = String.format(
                        Locale.US,
                        "{XVel: %.1f, YVel: %.1f, HVel: %.1f}",
                        odo.getVelX(DistanceUnit.MM),
                        odo.getVelY(DistanceUnit.MM),
                        odo.getHeadingVelocity(UnnormalizedAngleUnit.DEGREES)
                );
                telemetry.addData("Velocity", velocity);

                telemetry.addData("Status", odo.getDeviceStatus());
                telemetry.addData("Pinpoint Frequency", odo.getFrequency());
            }

            telemetry.addData("Loop Frequency", "%.1f Hz", frequency);
            telemetry.addData("Status", "Run Time: " + runtime.toString());
            telemetry.addData("Turret Currpos", curr);
            telemetry.update();
        }
    }
}
