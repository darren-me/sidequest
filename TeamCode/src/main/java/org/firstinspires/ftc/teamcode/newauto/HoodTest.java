package org.firstinspires.ftc.teamcode.newauto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.robot.Robot;

import org.firstinspires.ftc.teamcode.HardwareInit;
import org.firstinspires.ftc.teamcode.utility.RobotFunctions;

import java.security.Provider;

@Autonomous(name="HoodTest")
public class HoodTest extends LinearOpMode {
    @Override
    public void runOpMode() {
        HardwareInit hardware = new HardwareInit(hardwareMap,telemetry);
        RobotFunctions auto = new RobotFunctions(hardwareMap,telemetry);

        waitForStart();

        for (int i = 0; i < 3; i ++) {
            hardware.servoTest.setPosition(i * 0.05);
            telemetry.addData("Servo Pos",hardware.servoTest.getPosition());
            telemetry.update();
            sleep(5000);
        }
        hardware.servoTest.setPosition((0.115));
        sleep(500);
    }
}
