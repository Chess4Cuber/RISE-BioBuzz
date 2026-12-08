package org.firstinspires.ftc.teamcode.mechanisms.motorIntakeSystem;

import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class NaviMotorIntakeSystem {
    Gamepad gamepad1;
    Telemetry telemetry;
    boolean lastToggleUp = false;
    boolean lastToggleA = false;
    NaviMotorIntake intake;
    public MotorIntakeStates intakeState;

    public NaviMotorIntakeSystem(Gamepad gamepad1, Telemetry telemetry, HardwareMap hardwareMap) {

        intake = new NaviMotorIntake(gamepad1, telemetry, hardwareMap);

        this.gamepad1 = gamepad1;
        this.telemetry = telemetry;
        intakeState = MotorIntakeStates.RESTING;

    }

    public void setPositions(){
        switch(intakeState){
            case RESTING:
                intake.setPower(0);
                break;


            case INTAKING:
                intake.setPower(.55);
                break;

            case OUTTAKING:
                intake.setPower(-.55);
                break;
        }
    }

    public void controllerInput(){
        switch(intakeState) {
            case RESTING:
                if ((gamepad1.a != lastToggleA) && gamepad1.a) {
                    intakeState = MotorIntakeStates.INTAKING;
                }
                if ((gamepad1.dpad_up != lastToggleUp) && gamepad1.dpad_up) {
                    intakeState = MotorIntakeStates.OUTTAKING;
                }
                break;

            case INTAKING:
                if((gamepad1.dpad_up != lastToggleUp) && gamepad1.dpad_up){
                    intakeState = MotorIntakeStates.OUTTAKING;
                }
                if((gamepad1.a != lastToggleA) && gamepad1.a){
                    intakeState = MotorIntakeStates.RESTING;
                }
                break;

            case OUTTAKING:
                if((gamepad1.a != lastToggleA) && gamepad1.a) {
                    intakeState = MotorIntakeStates.INTAKING;
                }
                if((gamepad1.dpad_up != lastToggleUp) && gamepad1.dpad_up){
                    intakeState = MotorIntakeStates.RESTING;
                }
                break;
        }
        lastToggleUp = gamepad1.dpad_up;
        lastToggleA = gamepad1.a;
    }

    public void setMotorIntakeState(MotorIntakeStates state){
        intakeState = state;
    }



}