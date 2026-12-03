package org.firstinspires.ftc.teamcode.opmodes.testing.OldTesting;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.mechanisms.NaviChassis;
import org.firstinspires.ftc.teamcode.mechanisms.otherMechanisms.RadahnTransfer.RadahnServoIntakeSystem;

@TeleOp
public class IntakeTestingRadahn extends LinearOpMode {
    NaviChassis chassis;
    RadahnServoIntakeSystem intakeSystem;
    public ElapsedTime runtime = new ElapsedTime();
    double previousTime = 0;
    @Override
    public void runOpMode() throws InterruptedException {
        chassis = new NaviChassis(gamepad1, telemetry, hardwareMap);

        intakeSystem = new RadahnServoIntakeSystem(gamepad1, hardwareMap);

        while (opModeInInit()){
            telemetry.addLine("Waiting For Start");
            telemetry.update();
        }

        while (opModeIsActive()){
            chassis.robotCentricDrive();
            chassis.updatePose();

            intakeSystem.controllerInput();
            intakeSystem.setPositions();

//            telemetry.addData("Pose Estimate", chassis.getPose());
            telemetry.addData("loop time", runtime.seconds()-previousTime);
            telemetry.update();

            previousTime = runtime.seconds();
        }
    }
}
