package org.firstinspires.ftc.teamcode.darrenauto;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;
import org.firstinspires.ftc.teamcode.RobotFunctions;

import org.firstinspires.ftc.teamcode.utility.BallTrackerV2;

@Autonomous(name = "Servo Position Display", group = "Tuning")
public class AutoScenario1_1 extends LinearOpMode {

    BallTrackerV2 bt;
    RobotFunctions r;

    @Override
    public void runOpMode() throws InterruptedException {

        Servo selector = hardwareMap.get(Servo.class, "selector");
        bt = new BallTrackerV2(hardwareMap, telemetry);
        r = new RobotFunctions(hardwareMap, telemetry);
        waitForStart();
        selector.setPosition(0);

        bt.getBalls(3);
    }
}
