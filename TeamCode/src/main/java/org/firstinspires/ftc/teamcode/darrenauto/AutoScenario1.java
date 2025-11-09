package org.firstinspires.ftc.teamcode.darrenauto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.BasicAutoFunctions;
import org.firstinspires.ftc.teamcode.BallColorDetection;

@Autonomous(name="Scenario 1", group="Auto scenarios")
public class AutoScenario1 extends LinearOpMode {
    private BasicAutoFunctions auto;

    @Override
    public void runOpMode() throws InterruptedException {
        auto = new BasicAutoFunctions(hardwareMap, telemetry);

        telemetry.addLine("Waiting for start...");
        telemetry.update();

        waitForStart();

//        if (opModeIsActive()) {
//            telemetry.clear();
//            for (int i = 0; i < 3; i++) {
//                auto.Shoot(this);
//                auto.TurnTo(this,0,0.8);
//                auto.moveTo(this,0,-500-(i * 500),0.8, 0.03);
//                auto.moveTo(this,1000,-500-(i * 500),0.8, 0.03);
//                auto.moveTo(this,0,0,0.8, 0.03);
//            }
//            auto.Shoot(this);
//        }

    }
}
