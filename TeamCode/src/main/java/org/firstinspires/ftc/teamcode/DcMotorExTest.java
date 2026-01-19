package org.firstinspires.ftc.teamcode;

import android.util.Log;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

@TeleOp(name = "Test: Flywheel PIDF", group = "Test")
public class DcMotorExTest extends LinearOpMode {

    private DcMotorEx motor;
//    private DcMotor transfer;
//    private Servo servoTest;

    double targetVelocity = 1600;

    double P = 0.5;
    double I = 0.0;
    double D = 0.0;
    double F = 15;

    @Override
    public void runOpMode() {

        motor = hardwareMap.get(DcMotorEx.class, "motorTest");
//        transfer = hardwareMap.get(DcMotor.class,"transfer");
//        servoTest = hardwareMap.get(Servo.class, "servoTest");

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
            telemetry.addData("P", motor.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER).p);
            telemetry.addData("I", motor.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER).i);
            telemetry.addData("D", motor.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER).d);
            telemetry.addData("F", motor.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER).f);
            telemetry.addData("Current", motor.getCurrent(CurrentUnit.MILLIAMPS));
            Log.i("(PIDTUNING)", "Time: " + String.valueOf(this.getRuntime()));
            Log.i("(PIDTUNING)", "Velocity: " + String.valueOf(motor.getVelocity()));
            Log.i("(PIDTUNING)", "mA: " + String.valueOf(motor.getCurrent(CurrentUnit.MILLIAMPS)));

            //telemetry.addData("Servo position", servoTest.getPosition());
            telemetry.update();
        }
    }
}