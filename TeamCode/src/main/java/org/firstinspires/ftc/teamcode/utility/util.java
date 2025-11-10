package org.firstinspires.ftc.teamcode.utility;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.BasicAutoFunctions;
import org.firstinspires.ftc.teamcode.HardwareInit;

// util is a subclass of BasicAutoFunctions, inheriting all core parts of an opMode.
// From util extends more classes, all subclasses of the util subclass.
// This way, any important changes within util can be implemented to all utility classes.

public class util extends HardwareInit {
    public util(HardwareMap hardwareMap, Telemetry telemetry) {
        super(hardwareMap,telemetry);
    }

}
