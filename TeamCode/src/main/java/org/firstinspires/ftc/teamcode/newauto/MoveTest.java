package org.firstinspires.ftc.teamcode.newauto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.HardwareInit;
import org.firstinspires.ftc.teamcode.utility.RobotFunctions;

@Autonomous(name="Movement Testing",group="test")
public class MoveTest extends LinearOpMode {
    @Override
    public void runOpMode() {
        //HardwareInit hardware = new HardwareInit(hardwareMap,telemetry);
        RobotFunctions auto = new RobotFunctions(hardwareMap,telemetry);

        waitForStart();

        if (opModeIsActive()) {
            auto.moveTo(this,-20,-20,0,350);
            auto.moveTo(this,20,-20,0,350);
            auto.moveTo(this,0,-20,0,350);
            auto.moveTo(this,0,0,0,350);
            auto.TurnToV2(this,90,350);
            auto.TurnToV2(this,0,350);
        }
    }
}
