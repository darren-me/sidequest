package org.firstinspires.ftc.teamcode;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.TouchSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

import java.util.ArrayList;
import java.util.List;


/*
#double limelightLensHeightInches = 9.5;
double limelightMountAngleDegrees = 8.0;
#double double goalHeightInches = 29.5;
double angleToGoalDegrees = limelightMountAngleDegrees + targetOffsetAngle_Vertical;
double angleToGoalRadians = angleToGoalDegrees * (3.14159 / 180.0);
double distanceFromLimelightToGoalInches = (goalHeightInches - limelightLensHeightInches) / Math.tan(angleToGoalRadians);

 */
@TeleOp(name="DistanceTesting", group="Linear OpMode")
public class OdometryDistTesting extends LinearOpMode{
    GoBildaPinpointDriver odo;
    public void runOpMode() {
        try {
            odo = hardwareMap.get(GoBildaPinpointDriver.class, "odo");
            odo.setOffsets(-84.0, -168.0, DistanceUnit.MM);
            odo.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
            odo.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD, GoBildaPinpointDriver.EncoderDirection.FORWARD);
            odo.resetPosAndIMU();




            telemetry.addData("Status", "Initialized");
            telemetry.addData("X offset", odo.getXOffset(DistanceUnit.MM));
            telemetry.addData("Y offset", odo.getYOffset(DistanceUnit.MM));
            telemetry.addData("Device Version", odo.getDeviceVersion());
            telemetry.addData("Heading Scalar", odo.getYawScalar());
        } catch (Exception e) {
            telemetry.addData("Odometry", "Not Found");
        }
        Pose2D startPose = odo.getPosition();

        while (opModeIsActive()){
            if (odo != null) {
                odo.update();
                Pose2D currentPose = odo.getPosition();
                double dx = currentPose.getX(DistanceUnit.MM)
                        - startPose.getX(DistanceUnit.MM);

                double dy = currentPose.getY(DistanceUnit.MM)
                        - startPose.getY(DistanceUnit.MM);

                double distanceFromStartMM = Math.hypot(dx, dy);
                double distanceFromStartIn = distanceFromStartMM / 25.4;

                telemetry.addData("DistanceInches", distanceFromStartIn);
            }
            telemetry.update();
        }
    }


}
