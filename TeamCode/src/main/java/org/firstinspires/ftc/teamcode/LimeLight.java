package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name = "Limelight")
public class LimeLight extends OpMode{
    private Limelight3A limelight;
    private double tx;
    private double ty;
    private double distance;
    private SlidingAverage txAvg;
    private SlidingAverage tyAvg;
    private SlidingAverage distanceAvg;
    private double txAvgVal;
    private double tyAvgVal;
    private double distanceAver;
    private double cameraHeight = 16.0;
    private double apriltagHeight = 30.0;
    private double cameraAngle = 0.0;


    @Override
    public void init() {
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(0);
        limelight.start();
        txAvg = new SlidingAverage(5);
        tyAvg = new SlidingAverage(5);
        distanceAvg = new SlidingAverage(5);
        telemetry.addLine("Limelight");
        telemetry.update();
    }

    @Override
    public void loop() {
        LLResult result = limelight.getLatestResult();

        if (result != null && result.isValid()) {
            tx = result.getTx();
            ty = result.getTy();
            distance = calculateDistance(ty);
            txAvgVal = txAvg.update(tx);
            tyAvgVal = tyAvg.update(ty);
            distanceAver = distanceAvg.update(distance);
            telemetry.addData("tx: ", txAvgVal);
            telemetry.addData("ty:  ", tyAvgVal);
            telemetry.addData("Distance: ", distanceAver);
        } else {
            tx = ty = distance = Double.NaN;
            txAvgVal = tyAvgVal = distanceAver = Double.NaN;
            txAvg.reset();
            tyAvg.reset();
            distanceAvg.reset();
            telemetry.addLine("No Target Perceived");
        }
        telemetry.update();
    }
    private double calculateDistance(double ty) {
        double angle = Math.toRadians(cameraAngle + ty);
        return (apriltagHeight - cameraHeight) / Math.tan(angle);
    }
}
