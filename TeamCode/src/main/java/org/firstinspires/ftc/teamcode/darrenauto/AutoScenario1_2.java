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

        telemetry.addLine("Waiting for start...");
        telemetry.update();

        intake.setFast();
        intake.startIntake(false);

        auto.ballTrackerV2.intakeElement(0,2);
        auto.ballTrackerV2.intakeElement(1,1);
        auto.ballTrackerV2.intakeElement(2,1);
        auto.ballTrackerV2.turnToNextOuttake();

        double kP = 0.0035;
        double speed = 0.8;

        waitForStart();

        if (opModeIsActive()) {
            auto.moveTo(this,0,-1250,speed,kP);
            auto.shoot(this, new int[] {});

            for (int i = 0; i<3; i++) {
                auto.TurnTo(this,0,0.75);
                if (i!=0) {
                    auto.moveTo(this, 0, -1250 - (i * 610), speed, kP);
                }
                auto.selector.setPosition(0);
                auto.moveTo(this, 350, -1250-(i*610), speed, kP);
                auto.ballTrackerV2.getBalls(this,auto,3);
                if (i==0) {
                    auto.moveTo(this, 950, -1400, speed, kP);
                }
                auto.moveTo(this, 0, -1250, speed, kP);
                auto.shoot(this, new int[] {});
            }
        }
    }
}
