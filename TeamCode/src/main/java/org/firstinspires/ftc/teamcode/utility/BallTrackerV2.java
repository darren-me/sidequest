package org.firstinspires.ftc.teamcode.utility;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.util.ArrayList;
import java.util.Arrays;
// Ball intakePosition tracker goes: 0--> empty; 1--> purple; 2--> green

public class BallTrackerV2 extends util {
    public ArrayList<Integer> ballpos = new ArrayList<>(3);
    private int intakePosition = 0; // index of list for current voltage value
    private int outtakePosition = 0;
    private final Intake intake;
    private final BallColorDetection color;
    ArrayList<Double> intakePositions = new ArrayList<>();
    ArrayList<Double> outtakePositions = new ArrayList<>();

    public BallTrackerV2(HardwareMap hardwareMap, Telemetry telemetry) {
        super(hardwareMap, telemetry);
        intake = new Intake(hardwareMap, telemetry);
        color = new BallColorDetection(hardwareMap);
        selector.scaleRange(0, 1.0); // tune second value until its an optimal value for the servo
        for (int i = 0; i < 3; i++) {
            intakePositions.add(i, (i*0.38));
        }
        for (int i = 0; i < 3; i++) {
            outtakePositions.add(i, 0.16+(i*0.38));
        }
        for (int i = 0; i < 3; i++) {
            ballpos.add(i, 0);
        }
    }

    public void presetPos(int[] colors) { // ONLY to be used on preset positions (random)
        for (int color : colors) {
            ballpos.add(color);
        }
    }

    public void turnToEmpty() {
        turnToColor(0);
    }

    public void turnToColor(int color) {
        if (ballpos.contains(color)) {
            outtakePosition = ballpos.indexOf(color);
            selector.setPosition(outtakePositions.get(outtakePosition));
        }
    }

    public void turnToNextIntake() {
        intakePosition = (intakePosition + 1) % 3;
        selector.setPosition(intakePositions.get(intakePosition));
    }

    public void turnToNextOuttake() {
        outtakePosition = (outtakePosition + 1) % 3;
        selector.setPosition(outtakePositions.get(outtakePosition));
    }

    public void intakeElement(int position, int element) {
        ballpos.set(position, element); // Sets intake slot to whatever color it is
    }

    public void outtakeElementPos(int position) {
        ballpos.set(position, 0); // Sets position to empty
    }

    public void outtakeElement(int element) {
        ballpos.set(ballpos.indexOf(element), 0); // sets the first appearance of given
        // element to empty
    }

    public void getBalls(LinearOpMode opMode, int number) {
        int collected = 0;
        boolean found = false;
        intake.setFast();
        intake.startIntake(false);
        while (collected < number && opMode.opModeIsActive()) {
            int col = color.getColor(1, 0);
            if (col != 0) {
                intakeElement(collected,1); // Filler for now so that all the balls are there
                if (!found) {
                    turnToNextIntake();
                    collected++;
                    found = true;
                }
            }
            if (col == 0 && found) {
                found = false;
            }
        }
    }
}