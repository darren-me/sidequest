package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous(name="SquareTest", group="Test")
public class AutoOdoTest extends LinearOpMode {

    private BasicAutoFunctions auto;

    @Override
    public void runOpMode() throws InterruptedException {
        auto = new BasicAutoFunctions(hardwareMap);

        telemetry.addLine("Initialized. Waiting for start...");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
            for (int i = 1; i <= 5; i++) {
                auto.driveForwardp(this, telemetry, 500, 0.6);
                //auto.strafe(this, telemetry, 500, 0.6);
                auto.driveForwardp(this, telemetry, 0, 0.6);
                //auto.strafe(this, telemetry, 0, 0.6);
            }
        }
    }
}
