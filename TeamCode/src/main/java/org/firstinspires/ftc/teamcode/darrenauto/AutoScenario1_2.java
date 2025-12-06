package org.firstinspires.ftc.teamcode.darrenauto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.GoBildaPinpointDriver;
import org.firstinspires.ftc.teamcode.HardwareInit;
import org.firstinspires.ftc.teamcode.utility.RobotFunctions;
import org.firstinspires.ftc.teamcode.utility.Intake;

@Autonomous(name="Scenario 1 red", group="Auto scenarios")
public class AutoScenario1_2 extends LinearOpMode {

    GoBildaPinpointDriver odo;
    @Override
    public void runOpMode() throws InterruptedException {
        RobotFunctions auto = new RobotFunctions(hardwareMap, telemetry);
        Intake intake = new Intake(hardwareMap, telemetry);
        HardwareInit hardware = new HardwareInit(hardwareMap, telemetry);

        telemetry.addLine("Waiting for start...");
        telemetry.update();

        intake.setFast();
        intake.startIntake(false);

        auto.ballTrackerV2.intakeElement(0,2);
        auto.ballTrackerV2.intakeElement(1,1);
        auto.ballTrackerV2.intakeElement(2,1);

        waitForStart();

        if (opModeIsActive()) {
            auto.moveTo(this,0,-1320,0.4,0.01);
            auto.shoot(this, new int[] {});

//            for (int i = 0; i<3; i++) {
//                if (i!=0) {
//                    auto.moveTo(this, 0, -1320 - (i * 610), 0.4, 0.01);
//                }
//                auto.startMotors(0.25);
//                auto.ballTrackerV2.getBalls(this,3);
//                auto.moveTo(this, 1140, -1320-(i*610), 0.4, 0.01);
//                //collect function end
//                auto.moveTo(this, 0, -1320, 0.4, 0.01);
//                //shoot
//            }
        }
    }
}
