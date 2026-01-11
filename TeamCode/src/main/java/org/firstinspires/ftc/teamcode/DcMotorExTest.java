package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

@TeleOp(name = "Test: Flywheel PIDF", group = "Test")
public class DcMotorExTest extends LinearOpMode {

    private DcMotorEx motor;

    double targetVelocity = 2000;

    double P = 3;
    double I = 0.0;
    double D = 0.0;
    double F = 17.5;

    @Override
    public void runOpMode() {

        motor = hardwareMap.get(DcMotorEx.class, "motorTest");

        motor.setDirection(DcMotorSimple.Direction.REVERSE);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        motor.setPIDFCoefficients(
                DcMotor.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(P, I, D, F)
        );

        waitForStart();

        while (opModeIsActive()) {

            motor.setVelocity(targetVelocity);

            telemetry.addData("Target", targetVelocity);
            telemetry.addData("Velocity", motor.getVelocity());
            telemetry.addData("P", P);
            telemetry.addData("I", I);
            telemetry.addData("D", D);
            telemetry.addData("F", F);
            telemetry.update();
        }
    }
}
