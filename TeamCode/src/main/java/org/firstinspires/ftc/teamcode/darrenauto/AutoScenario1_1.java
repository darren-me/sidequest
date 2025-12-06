package org.firstinspires.ftc.teamcode.darrenauto;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.robot.Robot;

import org.firstinspires.ftc.teamcode.utility.BallTrackerV2;
import org.firstinspires.ftc.teamcode.utility.RobotFunctions;

@Autonomous(name = "NO TOUCHY PLEASE", group = "Tuning")
public class AutoScenario1_1 extends LinearOpMode {

    BallTrackerV2 bt;
    RobotFunctions robotFunctions;
    @Override
    public void runOpMode() throws InterruptedException {

        Servo selector = hardwareMap.get(Servo.class, "selector");
        bt = new BallTrackerV2(hardwareMap, telemetry);
        robotFunctions = new RobotFunctions(hardwareMap,telemetry);


        waitForStart();
        selector.setPosition(0);
        robotFunctions.startMotors(0.2);
        bt.getBalls(this,robotFunctions,3);
    }
}
