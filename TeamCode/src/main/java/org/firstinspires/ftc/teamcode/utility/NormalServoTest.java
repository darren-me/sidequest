package org.firstinspires.ftc.teamcode.utility;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.GoBildaPinpointDriver;
import org.firstinspires.ftc.teamcode.RobotFunctions;

@Autonomous(name="normalServoTest",group="testing")
public class NormalServoTest extends LinearOpMode {

    GoBildaPinpointDriver odo;
    @Override
    public void runOpMode() throws InterruptedException {
        Servo servo = hardwareMap.get(Servo.class, "selector");
        servo.setDirection(Servo.Direction.FORWARD);
        servo.scaleRange(0.0,1.0);

        telemetry.addLine("Waiting for start...");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            servo.setPosition(0);
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            telemetry.addData("Voltage",servo.getPosition());
            telemetry.update();
            servo.setPosition(1);
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            telemetry.addData("Voltage",servo.getPosition());
            telemetry.update();
        }
    }
}

