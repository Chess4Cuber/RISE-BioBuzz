package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.baseCode.control.PID_Controller;
import org.firstinspires.ftc.baseCode.hardware.chassis.MecanumChassis;
import org.firstinspires.ftc.baseCode.sensors.odometry.OdometryType;
import org.firstinspires.ftc.robotcore.external.Telemetry;

public class NaviChassis extends MecanumChassis {

    double CPR = 2000;
    double wheelDia = 1.26;
    double trackwidth = 12.36;
    double forwardOffset = -6.5;

    public PID_Controller TranslationalPID_X;
    public PID_Controller TranslationalPID_Y;
    public PID_Controller HeadingPID;
    public NaviChassis(Gamepad gamepad1, Telemetry telemetry, HardwareMap hardwareMap){
        super(new String[]{"fLeft", "fRight", "bRight", "bLeft"}, gamepad1, telemetry, hardwareMap);

        setOdometry(new String[]{"fLeft", "fRight", "bRight"}, OdometryType.THREE_WHEEL,
                new double[]{CPR, wheelDia, trackwidth, forwardOffset}, hardwareMap, 1, 1, 1);

        odo.leftSign = -1;
        odo.rightSign = 1;
        odo.middleSign = -1;


        TranslationalPID_X = new PID_Controller(0.038);
        TranslationalPID_Y = new PID_Controller(0.038);
        HeadingPID = new PID_Controller(0.02);

        setPID_Controller(TranslationalPID_X, TranslationalPID_Y, HeadingPID);

        frontLeft.setDirectionForward();
        frontRight.setDirectionReverse();
        backRight.setDirectionReverse();
        backLeft.setDirectionForward();
    }


}