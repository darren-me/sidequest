package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous(name="Scenario 1", group="Auto scenarios")
public class AutoScenario1 extends LinearOpMode {
    // I cant really do anything without the robot or the field
    // someone help me 😩😩😩
    private BasicAutoFunctions auto;

    @Override
    public void runOpMode() throws InterruptedException {
        auto = new BasicAutoFunctions(hardwareMap, telemetry);

        telemetry.addLine("Waiting for start...");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
            telemetry.clear();

            auto.Turn(this,45,1);
            auto.Shoot(this);
            auto.Turn(this,90,1);
            auto.moveTo(this,-500,0,1);
            auto.moveTo(this,-500,1000,1);
            auto.moveTo(this,0,0,1);
            auto.Turn(this,45,1);
            auto.Shoot(this);
            auto.moveTo(this,-1000,0,1);
            auto.moveTo(this,-1000,1000,1);
            auto.moveTo(this,0,0,1);
            auto.Shoot(this);
            auto.Turn(this,45,1);
            auto.moveTo(this,-1500,0,1);
            auto.moveTo(this,-1500,1000,1);
            auto.moveTo(this,0,0,1);
            auto.Shoot(this);
            auto.Turn(this,45,1);
            auto.moveTo(this,500,0,1);
        }
    }
}
