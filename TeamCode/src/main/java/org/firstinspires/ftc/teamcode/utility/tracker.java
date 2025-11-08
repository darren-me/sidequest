package org.firstinspires.ftc.teamcode.utility;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.BasicAutoFunctions;

import java.util.ArrayList;
import java.util.List;

public class tracker extends util {
    public static ArrayList<Integer> ballpos = new ArrayList<>();
    public static String alignment = "intake";

    public tracker(HardwareMap hardwareMap, Telemetry telemetry) {
        super(hardwareMap, telemetry);
    }
// The alignment will be different, since intake/outtake cannot both have a ball at the same time.
// The balls are tracked clockwise, with the point of alignment as first index in the ArrayList.

    public void setAlignment(String alignment) {
        if (alignment.equals("intake") || alignment.equals("outtake")) {
            tracker.alignment = alignment;
        } else {
            tele.addData("Bad Direction:","only intake/outtake ok");
            tele.update();
        }

    }

// Turn right is clockwise turn; left is counterclockwise. Think of it looking at the turning
// mechanism from above.

    public void turnRight() { // move all values one unit to the right by placing last element in first
        int last = ballpos.remove(2);
        ballpos.add(0,last);
        //selector.setDirection(Servo.Direction.REVERSE);
        //selector.setPosition(selector.getPosition()-120);
    }

    public void turnLeft() { // reverse of turnright
        int first = ballpos.remove(0);
        ballpos.add(2,first);
        //selector.setDirection(Servo.Direction.FORWARD);
        //selector.setPosition(selector.getPosition()+120);
    }



}
