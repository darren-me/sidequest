package org.firstinspires.ftc.teamcode.TeleOP;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.TouchSensor;
import com.qualcomm.robotcore.util.ElapsedTime;


//Trigger rolling effect upwards? Toggle DcMotor

@TeleOp(name = "shootingTrigger", group = "Test")

public class shootingTrigger extends LinearOpMode {
    private DcMotor motor;

    public void runOpMode(){
        motor = hardwareMap.get(DcMotor.class, "motorTest");
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        waitForStart();

        //cba to make a real trigger let's just code in a crappy hack.

        boolean trigger = false;

        while (opModeIsActive()){
            if (gamepad1.aWasPressed()){
                if (!trigger){
                    motor.setPower(1);
                    trigger = true;
                } else{
                    motor.setPower(0);
                    trigger = false;
                }
            }
        }
        /* Potential downsides:
        - this is a crappy hack.
        - power is ... maybe could be more refined.
         */
    }
}
