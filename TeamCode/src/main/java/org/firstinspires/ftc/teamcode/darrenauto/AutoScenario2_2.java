package org.firstinspires.ftc.teamcode.darrenauto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.utility.RobotFunctions;

@Autonomous(name="Scenario 2 red", group="Auto scenarios")
public class AutoScenario2_2 extends LinearOpMode{

    @Override
    public void runOpMode() throws InterruptedException {
        RobotFunctions auto = new RobotFunctions(hardwareMap, telemetry);

        telemetry.addLine("Waiting for start...");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
            telemetry.clear();
            //shoot
        }
    }
}
