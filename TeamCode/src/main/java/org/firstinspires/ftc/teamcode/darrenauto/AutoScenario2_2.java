package org.firstinspires.ftc.teamcode.darrenauto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.RobotFunctions;

@Autonomous(name="Scenario 2 blue, we collect", group="Auto scenarios")
public class AutoScenario2_2 extends LinearOpMode{
    private RobotFunctions auto;

    @Override
    public void runOpMode() throws InterruptedException {
        auto = new RobotFunctions(hardwareMap, telemetry);

        telemetry.addLine("Waiting for start...");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
            telemetry.clear();
//            auto.Shoot(this);

            auto.TurnTo(this, 0, 0.6);
            auto.moveTo(this, 0, 610, 0.6, 0.05);
            //collect function begin
            auto.moveTo(this, 1220, 610, 0.6, 0.05);
            //collect function end
            auto.moveTo(this, 0, 0, 0.6, 0.05);

//            auto.Shoot(this);


            auto.TurnTo(this, 0, 0.6);
            auto.moveTo(this, 1220, 0, 0.6, 0.05);
            //start collecting
            for (int i = 0; i<2; i++) {
                auto.moveTo(this, 1220, 50, 0.6, 0.05);
                auto.moveTo(this, 1250, 50, 0.6, 0.05);
                auto.moveTo(this, 1250, 0, 0.6, 0.05);
                auto.moveTo(this, 1220, 0, 0.6, 0.05);
            }
            auto.moveTo(this,0,0,0.6,0.05);
//            auto.Shoot(this);
        }
    }
}
