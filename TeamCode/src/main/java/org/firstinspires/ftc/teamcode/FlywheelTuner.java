package org.firstinspires.ftc.teamcode;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.utility.BallTrackerV2;

@Autonomous(name = "Lock Servo", group = "Test")
public class FlywheelTuner extends LinearOpMode {

    @Override
    public void runOpMode() {
        BallTrackerV2 tracker = new BallTrackerV2(hardwareMap, telemetry);

        waitForStart();

        tracker.selector.setPosition(0);

        while (opModeIsActive()) {
            idle();
        }
    }
}
