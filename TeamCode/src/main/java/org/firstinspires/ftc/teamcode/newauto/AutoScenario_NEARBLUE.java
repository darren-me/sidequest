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

        double movementVelocity = 350;

        waitForStart();

        intake.setFast();
        intake.startIntake(false);

        auto.servoTest.setPosition(0.065);
        auto.motor.setVelocity(1500);

        if (opModeIsActive()) {
            auto.moveTo(this, 0, -24, movementVelocity);
            //shoot
            auto.TurnTo(this, -40, movementVelocity);
            odo.resetPosAndIMU();
            for (int i=0; i<3; i++) {
                auto.TurnTo(this, 0, movementVelocity);
                auto.moveTo(this, 0, -36 - (i * -12), movementVelocity);
                auto.TurnTo(this, 0, movementVelocity);
                auto.startMotors(0.3);
                auto.beginCollect(this, 4);
                auto.TurnTo(this, 0, movementVelocity);
                auto.moveTo(this, 0, 0, movementVelocity);
                auto.TurnTo(this, 40, movementVelocity);
                // shoot
            }
        }
    }
}
