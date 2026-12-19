package org.firstinspires.ftc.teamcode.opmodes.auton;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.baseCode.math.Vector3D;
import org.firstinspires.ftc.teamcode.mechanisms.NaviChassis;
import org.firstinspires.ftc.teamcode.mechanisms.NaviChooChooSystem.NaviChooChooStates;
import org.firstinspires.ftc.teamcode.mechanisms.NaviChooChooSystem.NaviChooChooSystem;
import org.firstinspires.ftc.teamcode.mechanisms.NaviFlowerSystem.NaviFlowerArmSystem;
import org.firstinspires.ftc.teamcode.mechanisms.NaviFlowerSystem.NaviFlowerStates;
import org.firstinspires.ftc.teamcode.mechanisms.NaviGate;
import org.firstinspires.ftc.teamcode.mechanisms.motorIntakeSystem.MotorIntakeStates;
import org.firstinspires.ftc.teamcode.mechanisms.motorIntakeSystem.NaviMotorIntakeSystem;

@Autonomous
public class Two_Tip_Solo_Blue extends LinearOpMode {
    ElapsedTime runtime = new ElapsedTime();
    public enum AutoStep{
        SHOOTPRE,
        OPP_FLOWER_FIRST,
        OPP_FLOWER_SECOND,
        OPP_FLOWER_THIRD,
        OPP_FLOWER_INTAKE,
        OPP_BASE,
        SHOOT_FIRST,
        SIDE_FLOWER_FIRST,
        SIDE_FLOWER_SECOND,
        SIDE_FLOWER_INTAKE,
        BACK_OPP_BASE_FIRST,
        BACK_OPP_BASE_SECOND,
        SHOOT_SECOND,
        PARK
    }

    public enum ShootCycle{
        FIRST_SET,
        INTAKE,
        SECOND_SET
    }

    double Intake_Seconds = 2;
    ElapsedTime intakeTimer = new ElapsedTime();
    boolean shotStarted = false;

    NaviChassis chassis;
    NaviMotorIntakeSystem intake;
    NaviChooChooSystem chooChoo;
    NaviFlowerArmSystem flowerArm;
    NaviGate gate;

    AutoStep parkingStep;
    ShootCycle cycleStep;
    Vector3D poseVector = new Vector3D(0,0,0);
    Vector3D targetPose = new Vector3D(0, 0, 0);
    double tolerance = 4;


    @Override
    public void runOpMode() throws InterruptedException {

        chassis = new NaviChassis(gamepad1, telemetry, hardwareMap);
        intake = new NaviMotorIntakeSystem(gamepad1, telemetry, hardwareMap);
        chooChoo = new NaviChooChooSystem(gamepad1, telemetry, hardwareMap);
        flowerArm = new NaviFlowerArmSystem(gamepad1, telemetry, hardwareMap);
        gate = new NaviGate(gamepad1, hardwareMap);

        parkingStep = AutoStep.SHOOTPRE;
        cycleStep = ShootCycle.FIRST_SET;

        while (opModeInInit()){
            intake.setMotorIntakeState(MotorIntakeStates.RESTING);
            chooChoo.initializePosition();
            flowerArm.setPositions();

            telemetry.update();
        }

        runtime.reset();

        while (opModeIsActive()){
            chassis.updatePose();
            intake.setPositions();
            chooChoo.controllerInput();
            chooChoo.setPositions();
            flowerArm.setPositions();
            autonBlue();

            chassis.goToPosePID(targetPose);
            poseVector.set(chassis.odo.getX(), chassis.odo.getY(), chassis.getPose()[2]);
            Telemetry();
            telemetry.update();
        }
    }

    public void autonBlue(){

        switch(parkingStep){
            case SHOOTPRE:
                if(shootIntakeShoot()){
                    parkingStep = AutoStep.OPP_FLOWER_FIRST;
                    runtime.reset();
                }
                break;

            case OPP_FLOWER_FIRST:
                    targetPose.set(90,0,0);

                if(targetPose.findDistance(poseVector) < tolerance){
                    parkingStep = AutoStep.OPP_FLOWER_SECOND;
                    flowerArm.setFlowerState(NaviFlowerStates.EXTENDED);
                    flowerArm.setPositions();

                    runtime.reset();
                }
                break;

            case OPP_FLOWER_SECOND:

                intake.setMotorIntakeState(MotorIntakeStates.INTAKING);


                targetPose.set(100,11,0);

                if(targetPose.findDistance(poseVector) < tolerance){
                    parkingStep = AutoStep.OPP_FLOWER_THIRD;

                    runtime.reset();
                }
                break;

            case OPP_FLOWER_THIRD:
                targetPose.set(120,11,5);

                if(targetPose.findDistance(poseVector) < tolerance){
                    parkingStep = AutoStep.OPP_FLOWER_INTAKE;

                    runtime.reset();
                }
                break;

            case OPP_FLOWER_INTAKE:

                if(runtime.seconds() > 2.5){
                    parkingStep = AutoStep.OPP_BASE;
                    runtime.reset();
                }

                break;

            case OPP_BASE:
                targetPose.set(115,0,-180);

                if(targetPose.findDistance(poseVector) < tolerance){
                    intake.setMotorIntakeState(MotorIntakeStates.RESTING);
                    parkingStep = AutoStep.SHOOT_FIRST;

                    runtime.reset();
                }
                break;

            case SHOOT_FIRST:
                if(shootIntakeShoot()){
                    parkingStep = AutoStep.SIDE_FLOWER_FIRST;
                    flowerArm.setFlowerState(NaviFlowerStates.RETRACTED);
                    runtime.reset();
                }
                break;

            case SIDE_FLOWER_FIRST:

                targetPose.set(100, 29.6, -180);

                if(targetPose.findDistance(poseVector) < tolerance){
                    parkingStep = AutoStep.SIDE_FLOWER_SECOND;
                    intake.setMotorIntakeState(MotorIntakeStates.INTAKING);

                    runtime.reset();
                }
                break;

            case SIDE_FLOWER_SECOND:
                targetPose.set(34, 28, 91);
                flowerArm.setFlowerState(NaviFlowerStates.EXTENDED);
                flowerArm.setPositions();

                if(targetPose.findDistance(poseVector) < tolerance){
                    parkingStep = AutoStep.SIDE_FLOWER_INTAKE;

                    runtime.reset();
                }
                break;

            case SIDE_FLOWER_INTAKE:
                targetPose.set(34, 44, 91);

                if(targetPose.findDistance(poseVector) < tolerance) {

                    if (runtime.seconds() > 2.5) {
                        parkingStep = AutoStep.BACK_OPP_BASE_FIRST;
                    }
                }

                break;

            case BACK_OPP_BASE_FIRST:
                targetPose.set(100, 26.6, -180);

                if(targetPose.findDistance(poseVector) < tolerance){
                    parkingStep = AutoStep.BACK_OPP_BASE_SECOND;

                    runtime.reset();
                }
                break;

            case BACK_OPP_BASE_SECOND:
                targetPose.set(115,0,-180);

                if(targetPose.findDistance(poseVector) < tolerance){
                    parkingStep = AutoStep.SHOOT_SECOND;

                    runtime.reset();
                }
                break;

            case SHOOT_SECOND:

                if(shootIntakeShoot()){
                    parkingStep = AutoStep.PARK;
                    runtime.reset();
                }
                break;

            case PARK:
                targetPose.set(125,43,-180);

                break;
        }
    }

    private boolean shootIntakeShoot() {
        switch (cycleStep) {
            case FIRST_SET:
                if (shoot()) {
                    intake.setMotorIntakeState(MotorIntakeStates.INTAKING);
                    intakeTimer.reset();
                    cycleStep = cycleStep.INTAKE;
                }
                break;
            case INTAKE:
                if (intakeTimer.seconds() >= Intake_Seconds) {
                    intake.setMotorIntakeState(MotorIntakeStates.RESTING);
                    cycleStep = cycleStep.SECOND_SET;
                }
                break;
            case SECOND_SET:
                if (shoot()) {
                    cycleStep = cycleStep.FIRST_SET; // ready to be used again
                    return true;
                }
                break;
        }
        return false;
    }

    // Fires the choo choo once. Returns true when it is back to RESTING.
    private boolean shoot() {

        if (chooChoo.chooChooState != NaviChooChooStates.RESTING) {
            return false;
        }

        if (!shotStarted) {
            chooChoo.setChooChooState(NaviChooChooStates.ROTATING);
            shotStarted = true;
            return false;
        }
        shotStarted = false;
        return true;
    }

    public void Telemetry(){

        telemetry.addData("Auton State", parkingStep);

        telemetry.addData("Pose Estimate X:", chassis.getPose()[0]);
        telemetry.addData("Pose Estimate Y:", chassis.getPose()[1]);
        telemetry.addData("Pose Estimate Angle:", chassis.getPose()[2]);

        telemetry.addData("HeadingPID error", chassis.HeadingPID.error);
        telemetry.addData("TranslationalX error", chassis.TranslationalPID_X.error);
        telemetry.addData("TranslationalY error", chassis.TranslationalPID_Y.error);
        telemetry.addData("Distance to Pose", targetPose.findDistance(chassis.getPoseVector()));

        telemetry.addData("X PID Proportion", chassis.TranslationalPID_X.P);
        telemetry.addData("Y PID Proportion", chassis.TranslationalPID_Y.P);
        telemetry.addData("Heading PID Proportion", chassis.HeadingPID.P);

        telemetry.addData("TranslationalX PID Derivative", chassis.TranslationalPID_X.D);
        telemetry.addData("TranslationalY PID Derivative", chassis.TranslationalPID_Y.D);

        telemetry.addData("X PID Integral", chassis.TranslationalPID_X.I);
        telemetry.addData("Y PID Integral", chassis.TranslationalPID_Y.I);
        telemetry.addData("Heading PID Integral", chassis.HeadingPID.I);


        telemetry.addData("runtime", runtime.seconds());

    }
}

