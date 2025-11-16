package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.TouchSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

@TeleOp(name="peepeepoopoo", group="Linear OpMode")
public class peepeepoopoo extends LinearOpMode {
    private final ElapsedTime runtime = new ElapsedTime();
    //TouchSensor test_magnetic;
    private Servo servoTest;
    private Limelight3A limelight;


    @Override
    public void runOpMode() {
        // Initialize the hardware variables. Note that the strings used here must correspond
        // to the names assigned during the robot configuration step on the DS or RC devices.
        DcMotor roto = hardwareMap.get(DcMotor.class, "turretMotor");
        //test_magnetic = hardwareMap.get(TouchSensor.class, "testDis");
        servoTest = hardwareMap.get(Servo.class, "servoTest");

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

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        limelight = hardwareMap.get(Limelight3A.class, "limelight");

        telemetry.setMsTransmissionInterval(11);

        limelight.pipelineSwitch(0);

        /*
         * Starts polling for data.
         */
        limelight.start();

        // Wait for the game to start (driver presses START)
        waitForStart();
        runtime.reset();

        double zeroed = roto.getCurrentPosition();

        // run until driver presses STOP
        while (opModeIsActive()) {

            LLResult result = limelight.getLatestResult();
            if (result != null) {
                if (result.isValid()) {
                    Pose3D botpose = result.getBotpose();
                    telemetry.addData("tx", result.getTx());
                    telemetry.addData("ty", result.getTy());
                    telemetry.addData("Botpose", botpose.toString());
                }
            }

            double max;

            // Slowdown factor. Increase this number to scale down power sent to motor
            double K = 3;

            // POV Mode uses left joystick to go forward & strafe, and right joystick to rotate.
            // Pushing stick forward gives negative value
            double lateral = gamepad1.left_stick_x;

            // Combine the joystick requests for each axis-motion to determine each wheel's power.
            // Set up a variable for each drive wheel to save the power level for telemetry.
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


            if (angle > 900 || angle < -900){
                K = 14;
            } else{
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
            if (gamepad1.right_stick_y >= 0.5){
                servoTest.setPosition(servoTest.getPosition()-0.001);
            } else if (gamepad1.right_stick_y <= -0.5){
                servoTest.setPosition(servoTest.getPosition()+0.001);
            }

            // Show status and motor power in the logging section
            telemetry.addData("Status", "Run Time: " + runtime.toString());
            telemetry.addData("Position", "Currpos: " + curr);
            telemetry.update();
        }
    }
}