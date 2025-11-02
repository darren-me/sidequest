package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous(name="Scenario 1", group="Auto scenarios")
public class AutoScenario1 extends LinearOpMode {
    private BasicAutoFunctions auto;

    @Override
    public void runOpMode() throws InterruptedException {
        auto = new BasicAutoFunctions(hardwareMap, telemetry);

        telemetry.addLine("Waiting for start...");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
            telemetry.clear();
            for (int i=0; i<3; i++) {
                auto.Shoot(this);
                auto.TurnTo(this,0,1);
                auto.moveTo(this,0,-500-(i*500),1);
                auto.moveTo(this,1000,-500-(i*500),1);
                auto.moveTo(this,0,0,1);
            }
            auto.Shoot(this);
        }
    }
}
