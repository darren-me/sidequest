package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

@TeleOp(name = "Test: DcMotorEx Velocity", group = "Test")
public class DcMotorExTest extends LinearOpMode {

    // Declare the motor as DcMotorEx
    private DcMotorEx motor;
//    PIDFCoefficients pidfNew = new PIDFCoefficients(7, 0, 0.1, 12.5);

    @Override
    public void runOpMode() {
        // Initialize the motor from the hardware map
        // Replace "test_motor" with the name in your robot configuration
        motor = hardwareMap.get(DcMotorEx.class, "motorTest");

        // Essential: Set to RUN_USING_ENCODER for velocity-based control
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Optional: Set zero power behavior (BRAKE stops immediately, FLOAT drifts)
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        telemetry.addData("Status", "Initialized.");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // Target velocity calculation:
            // For example, set a max speed of 2000 ticks per second based on trigger input
            double targetVelocity = 2000;

            // Set the motor's velocity in ticks per second
            motor.setVelocity(targetVelocity);
//            motor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfNew);

            // Read the current velocity and PIDF coefficients for debugging
            double currentVelocity = motor.getVelocity();
            PIDFCoefficients coefficients = motor.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);

            // Output data to the Driver Station
            telemetry.addData("Target Velocity", targetVelocity);
            telemetry.addData("Actual Velocity", currentVelocity);
            telemetry.addData("P Coefficient", coefficients.p);
            telemetry.addData("I Coefficient", coefficients.i);
            telemetry.addData("D Coefficient", coefficients.d);
            telemetry.addData("F (Feedforward)", coefficients.f);
            telemetry.update();
        }
    }
}
