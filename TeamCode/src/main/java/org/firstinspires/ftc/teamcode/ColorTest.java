package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;

import org.firstinspires.ftc.teamcode.utility.BallColorDetection;

@TeleOp
public class ColorTest extends LinearOpMode {
    private NormalizedColorSensor test_color;
    private BallColorDetection balls;

    @Override
    public void runOpMode() {
        test_color = hardwareMap.get(NormalizedColorSensor.class, "test_color");
        balls = new BallColorDetection(hardwareMap);

        waitForStart();

        while (opModeIsActive()) {
            long startTime = System.currentTimeMillis();
            double col = balls.getColor(100, 0);
            telemetry.addData("Current color 0=none, 1=purple, 2=green", col);
            telemetry.addData("That just took", System.currentTimeMillis() - startTime);
            telemetry.update();
        }
    }
}

