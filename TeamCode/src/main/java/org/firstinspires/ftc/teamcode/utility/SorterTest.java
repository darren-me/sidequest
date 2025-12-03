package org.firstinspires.ftc.teamcode.utility;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.GoBildaPinpointDriver;

@Autonomous(name="SorterTest",group="testing")
public class SorterTest extends LinearOpMode {
    BallTrackerV2 ballTracker = new BallTrackerV2(hardwareMap,telemetry);

    @Override
    public void runOpMode() throws InterruptedException {

        telemetry.addLine("Waiting for start...");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            ballTracker.turnToNext();
        }
    }
}

