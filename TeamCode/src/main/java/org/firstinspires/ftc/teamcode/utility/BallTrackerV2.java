package org.firstinspires.ftc.teamcode.utility;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.AxonServo;

import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;


// Ball position tracker goes: 0--> empty; 1--> purple; 2--> green

public class BallTrackerV2 extends util {
    public ArrayList<Integer> ballpos = new ArrayList<>(3);
    List<Integer> intakePositions = List.of(1, 2, 3);
    private int position = 0; // index of list for current voltage value
    private float maxDegrees = 350; // How far the servo controlling spindexer can go

    public BallTrackerV2(HardwareMap hardwareMap, Telemetry telemetry) {
        super(hardwareMap, telemetry);
        for (int i = 0; i < 3; i++) {
            ballpos.add(i, 0);
        }
    }


    public void turnToEmpty() {
        turnToColor(0);
    }

    public void turnToColor(int color) {
        int colorLocation = ballpos.indexOf(color);
        position = colorLocation;
        selector.setPosition(intakePositions.get(position));
    }

    public void turnToNext() {
        position++;
        selector.setPosition(intakePositions.get(position));
    }

    public void intakeElement(int element) {
        ballpos.set(0, element); // Sets intake slot to whatever color it is
    }

    public void outtakeElement() {
        ballpos.set(0,0); // Sets outtake slot to empty
    }
}
