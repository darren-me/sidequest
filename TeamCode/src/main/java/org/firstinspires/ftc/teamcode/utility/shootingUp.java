package org.firstinspires.ftc.teamcode.utility;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;


//Trigger rolling effect upwards? Toggle DcMotor

@TeleOp(name = "shootingTrigger", group = "Test")

public final class shootingUp{
    //public DcMotor motor;
    public boolean trigger = false;

    /*Motor hardware to be incorporated into the main code
    motor = hardwareMap.get(DcMotor.class, "motorOut");
    motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
    motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
     */

    public void beginShoot(){
        if (!trigger){
            //motor.setPower(1);
            trigger = true;
        } else{
            //motor.setPower(0);
            trigger = false;
        }
    }
    /* Potential downsides:
        - this is a crappy hack.
        - power is ... maybe could be more refined.
        - Note: This is not for shooting the actual ball rather to bring it up to the shooter
        mechanism. Renaming in progress...
         */
}
