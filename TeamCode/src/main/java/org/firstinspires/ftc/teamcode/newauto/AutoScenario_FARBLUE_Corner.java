package org.firstinspires.ftc.teamcode.newauto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.utility.Intake;
import org.firstinspires.ftc.teamcode.utility.RobotFunctions;

@Autonomous(name="S2 Blue", group="New Scenarios")
public class AutoScenario_FARBLUE_Corner extends LinearOpMode{

    @Override
    public void runOpMode() throws InterruptedException {
        RobotFunctions auto = new RobotFunctions(hardwareMap, telemetry);
        Intake intake = new Intake(hardwareMap, telemetry);

        telemetry.addLine("Waiting for start...");
        telemetry.update();

        auto.ballTrackerV2.intakeElement(0,2);
        auto.ballTrackerV2.intakeElement(1,1);
        auto.ballTrackerV2.intakeElement(2,1);

        int movementVelocity = 410;
        double shootVel = 2080;

        waitForStart();

        auto.servoTest.setPosition(0.075);
        auto.motor.setPower(0.98);

        intake.setFast();
        intake.startIntake(false);

        if (opModeIsActive()) {
            telemetry.clear();
            auto.moveToV2(this,0,-8,movementVelocity);
            auto.shootV2(this, shootVel,800,1);
            for (int i = 0; i < 2; i++) {
                auto.TurnToV2(this,-1,movementVelocity);
                auto.moveToV2(this,41,-4,movementVelocity);
                auto.TurnToV2(this,-65,movementVelocity);
                auto.startMotors(0.2);
                sleep(400);
                auto.stopMotors();
                auto.ballTrackerV2.getBalls(this, auto, 3,10);
                auto.TurnToV2(this,0,movementVelocity);
                auto.moveToV2(this,26,0,movementVelocity);
                if (i==0) {
                    auto.moveToV2(this,0,-8,movementVelocity);
                    auto.TurnToV2(this,0,movementVelocity);
                    auto.shootV2(this, shootVel,800,1);
                    auto.moveToV2(this, 4, -7, movementVelocity);
                } else {
                    auto.moveToV2(this,8,-31.5,movementVelocity);
                }
            }
        }
    }
}
