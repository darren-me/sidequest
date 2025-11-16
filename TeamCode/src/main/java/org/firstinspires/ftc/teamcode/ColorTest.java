package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.NormalizedColorSensor;
import com.qualcomm.robotcore.hardware.NormalizedRGBA;
import org.firstinspires.ftc.teamcode.BallColorDetection;

@TeleOp
public class ColorTest extends LinearOpMode {
    private NormalizedColorSensor test_color;
    final double greenMin = 0.4;
    final double purpleMin = 0.2;
    private BallColorDetection balls;

    @Override
    public void runOpMode() {
        test_color = hardwareMap.get(NormalizedColorSensor.class, "test_color");
        balls = new BallColorDetection(hardwareMap);

        waitForStart();

        while (opModeIsActive()) {
            long startTime = System.currentTimeMillis();
            double col = balls.getColor(20, 30);
            telemetry.addData("HELP ME", col);
            telemetry.addData("That just took", System.currentTimeMillis() - startTime);
            telemetry.update();
        }
    }
}

