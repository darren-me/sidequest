package org.firstinspires.ftc.teamcode.TeleOP;

import org.firstinspires.ftc.teamcode.utility.shootingUp;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.RobotLog;
import org.firstinspires.ftc.teamcode.utility.PIDFController;


@TeleOp(name = "mainShooting", group = "Test")
public class shootingButton extends LinearOpMode{
    private DcMotor motorUp;
    //NAME FOR WHICH MOTOR later
    private shootingUp shootingup;

    public void runOpMode(){
        motorUp = hardwareMap.get(DcMotor.class, "motorOut");
        motorUp.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motorUp.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motorUp.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        while (opModeIsActive()){
            //Start of shooting activation using button (Ask Ethan for which one)
            if (gamepad1.aWasPressed()){
                shootingup.beginShoot();
                //motor is constant huh cool.
            }
        }
    }


}
