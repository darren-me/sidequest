package org.firstinspires.ftc.teamcode.darrenauto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.utility.RobotFunctions;

@Autonomous(name="Scenario 2 blue, we shoot", group="Auto scenarios")
public class AutoScenario2_1a extends LinearOpMode{

    @Override
    public void runOpMode() throws InterruptedException {
        RobotFunctions auto = new RobotFunctions(hardwareMap, telemetry);

        telemetry.addLine("Waiting for start...");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
            telemetry.clear();
//            auto.Shoot(this);
            auto.TurnTo(this, 0, 0.6);
            auto.moveTo(this, 0, -60, 0.6, 0.05);
            //collect function begin
            auto.moveTo(this, 1220, -60, 0.6, 0.05);
            //collect function end
            auto.moveTo(this, 0, 0, 0.6, 0.05);
//            auto.Shoot(this);

            auto.TurnTo(this, 0, 0.6);
            auto.moveTo(this, 0, -600, 0.6, 0.05); // -540 so it can hit the opener
            //collect function begin
            auto.moveTo(this, 1220, -600, 0.6, 0.05);
            //collect function end
            auto.moveTo(this, 0, 0, 0.6, 0.05);
//            auto.Shoot(this);
        }
    }
}
