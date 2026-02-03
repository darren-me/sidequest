package org.firstinspires.ftc.teamcode.newauto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.GoBildaPinpointDriver;
import org.firstinspires.ftc.teamcode.utility.Intake;
import org.firstinspires.ftc.teamcode.utility.RobotFunctions;

@Autonomous(name="S1 Blue", group="New Scenarios")
public class AutoScenario_NEARBLUE extends LinearOpMode {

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
        double shootVel = 1700;

        waitForStart();

        this.resetRuntime();

        intake.setFast();
        intake.startIntake(false);

        auto.servoTest.setPosition(0.08);
//        if (auto.voltageSensor.getVoltage() > 13.1) {
//            auto.servoTest.setPosition(0.07);
//        }
        auto.motor.setPower(1);

        if (opModeIsActive()) {
            auto.moveToV2(this, -40, 0, 300);
            //auto.shootV3blue(this,shootVel);
            auto.shootV2(this,shootVel,350,2.4);
            auto.TurnToV2(this,0,movementVelocity);
            auto.TurnToV2(this, 45, movementVelocity);
            auto.resetOdo();
            auto.TurnToV2(this, 0, movementVelocity);
            auto.roto.setPower(-0.4);
            sleep((long) (200 * (12.5 / auto.voltageSensor.getVoltage())));
            auto.roto.setPower(0);
            for (int i=0; i<3; i++) {
                auto.moveToV2(this, 8, 6.5 + (i * 24), movementVelocity);
                auto.TurnToV2(this, 0, movementVelocity);
                auto.startMotors(0.15);
                auto.ballTrackerV2.getBalls(this,auto,2,3);
                if (i==1) {
                    auto.startMotors(-0.5);
                    sleep(800);
                    auto.stopMotors();
                }
                telemetry.addData("time",this.getRuntime());
                telemetry.update();
                if (this.getRuntime() < 25) {
                    auto.moveToV2(this, 0, 0, movementVelocity);
                    auto.TurnToV2(this, 0, movementVelocity);
                    auto.shootV2(this, shootVel,350,2.4);
                }
            }
        }
    }
}