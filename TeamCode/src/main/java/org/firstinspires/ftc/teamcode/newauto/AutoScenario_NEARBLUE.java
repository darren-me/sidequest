package org.firstinspires.ftc.teamcode.newauto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.GoBildaPinpointDriver;
import org.firstinspires.ftc.teamcode.utility.Intake;
import org.firstinspires.ftc.teamcode.utility.RobotFunctions;

@Autonomous(name="S1 Blue", group="New Scenarios")
public class AutoScenario_NEARBLUE extends LinearOpMode {

    GoBildaPinpointDriver odo;

    @Override
    public void runOpMode() throws InterruptedException {
        RobotFunctions auto = new RobotFunctions(hardwareMap, telemetry);
        Intake intake = new Intake(hardwareMap, telemetry);

        telemetry.addLine("Waiting for start...");
        telemetry.update();

        auto.ballTrackerV2.intakeElement(0,2);
        auto.ballTrackerV2.intakeElement(1,1);
        auto.ballTrackerV2.intakeElement(2,1);

        double kP = 0.001;
        double speed = 0.9;

        waitForStart();

        intake.setFast();
        intake.startIntake(false);

        auto.servoTest.setPosition(0.065);

        auto.motor.setPower(0.7);

        if (opModeIsActive()) {
            auto.moveTo(this,-600,0,speed,kP);
            auto.TurnTo(this,0,0.75);
            auto.shoot(this, new int[] {});

            auto.moveTo(this,-600,1200,speed,kP);

            auto.TurnTo(this,36,0.75);

            auto.resetOdo();

            for (int i = 0; i<3; i++) {
                auto.TurnTo(this,0,0.75);
                if (i!=0) {
                    auto.moveTo(this, -200, 1325 + (i * 610), speed, kP);
                }
                if (i==1) {
                    auto.TurnTo(this, 5, 0.75);
                } else {
                    auto.TurnTo(this,0,0.75);
                }
                auto.startMotors(0.35);
                this.sleep(500);
                auto.ballTrackerV2.getBalls(this,auto,3);
                auto.startMotors(-0.5);
                this.sleep(500);
                auto.TurnTo(this,0,0.75);
                if (i!=2) {
                    auto.moveTo(this, -200, 1250, speed, kP);
                    auto.TurnTo(this,0,0.75);
                    auto.shoot(this, new int[] {});
                } else {
                    assert true;
                }
            }
        }
    }
}
