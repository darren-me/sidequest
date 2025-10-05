package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name="TestProgram", group="Testing")
public class TestProgram extends LinearOpMode {

    @Override
    public void runOpMode() {
        waitForStart();

        while (opModeIsActive()) {
            // Joysticks (raw values from FTC SDK)
            telemetry.addData("Left Stick X", gamepad1.left_stick_x);
            telemetry.addData("Left Stick Y", gamepad1.left_stick_y);
            telemetry.addData("Right Stick X", gamepad1.right_stick_x);
            telemetry.addData("Right Stick Y", gamepad1.right_stick_y);

            // Triggers
            telemetry.addData("Left Trigger",  gamepad1.left_trigger);
            telemetry.addData("Right Trigger", gamepad1.right_trigger);

            // Bumpers
            telemetry.addData("Left Bumper",  gamepad1.left_bumper);
            telemetry.addData("Right Bumper", gamepad1.right_bumper);

            // Dpad (booleans only)
            telemetry.addData("Dpad Up",    gamepad1.dpad_up);
            telemetry.addData("Dpad Down",  gamepad1.dpad_down);
            telemetry.addData("Dpad Left",  gamepad1.dpad_left);
            telemetry.addData("Dpad Right", gamepad1.dpad_right);

            // Buttons
            telemetry.addData("A", gamepad1.a);
            telemetry.addData("B", gamepad1.b);
            telemetry.addData("X", gamepad1.x);
            telemetry.addData("Y", gamepad1.y);

            // Stick buttons + misc
            telemetry.addData("Left Stick Btn", gamepad1.left_stick_button);
            telemetry.addData("Right Stick Btn", gamepad1.right_stick_button);
            telemetry.addData("Start", gamepad1.start);
            telemetry.addData("Back", gamepad1.back);
            telemetry.addData("Guide", gamepad1.guide);

            telemetry.update();
        }
    }
}
