package com.udacity.catpoint.service;

import com.udacity.catpoint.application.StatusListener;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;


import com.udacity.catpoint.data.Sensor;
import com.udacity.catpoint.data.SensorType;

import com.udacity.catpoint.data.AlarmStatus;
import com.udacity.catpoint.data.ArmingStatus;

import com.udacity.catpoint.data.SecurityRepository;

import com.udacity.catpoint.image.ImageService;

import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.Set;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.Mockito.*;


import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit test for simple App.
 */
@ExtendWith(MockitoExtension.class)
public class SecurityServiceTest
{
    @Mock private SecurityRepository securityRepository;
    @Mock private ImageService imageService;
    private SecurityService securityService;
    @BeforeEach
    void setUp(){
        securityService =new SecurityService(securityRepository,imageService);
    }
    /**
     * Rigorous Test :-)
     */
    @Test
    void armedSensorActivatedShouldBecomePendingAlarm(){
        Sensor sensor = new Sensor("1",SensorType.DOOR);
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.NO_ALARM);
        securityService.changeSensorActivationStatus(sensor,true);
        verify(securityRepository).setAlarmStatus(AlarmStatus.PENDING_ALARM);
    }
    @ParameterizedTest
    @EnumSource(value = ArmingStatus.class,names = {"ARMED_HOME","ARMED_AWAY"})
    void armingSystemShouldResetSensorsForAnyArmedState(
            ArmingStatus armingStatus){
        Sensor sensor = new Sensor("1",SensorType.DOOR);
        sensor.setActive(true);
        when(securityRepository.getSensors()).thenReturn(Set.of(sensor));
        securityService.setArmingStatus(armingStatus);
        verify(securityRepository).updateSensor(sensor);
    }
    @Test
    void pendingAlarmSensorActivatedShouldBecomeAlarm(){
        Sensor sensor = new Sensor("1",SensorType.DOOR);
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.PENDING_ALARM);
        securityService.changeSensorActivationStatus(sensor,true);
        verify(securityRepository).setAlarmStatus(AlarmStatus.ALARM);
    }

    @Test
    void pendingAlarmAllSensorsInactiveShouldReturnToNoAlarm(){
        Sensor sensor = new Sensor("1",SensorType.DOOR);
        sensor.setActive(true);
        Set<Sensor> sensors = new HashSet<>();
        sensors.add(sensor);
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.PENDING_ALARM);
        when(securityRepository.getSensors()).thenReturn(sensors);
        securityService.changeSensorActivationStatus(sensor,false);
        verify(securityRepository).setAlarmStatus(AlarmStatus.NO_ALARM);
    }
    @Test
        void alarmStateShouldNotChangeWhenAlreadyAlarm(){
        Sensor sensor = new Sensor("1",SensorType.DOOR);
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.ALARM);
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        securityService.changeSensorActivationStatus(sensor,true);
        verify(securityRepository,never()).setAlarmStatus(AlarmStatus.PENDING_ALARM);
    }
    @Test
            void activeSensorActivatedAgainShouldBecomeAlarm(){
        Sensor sensor = new Sensor("1",SensorType.DOOR);
        sensor.setActive(true);
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.PENDING_ALARM);
        securityService.changeSensorActivationStatus(sensor,true);
        verify(securityRepository).setAlarmStatus(AlarmStatus.ALARM);
    }
    @Test
            void inactiveSensorDeactivatedAgainShouldNotChangeAlarm(){
        Sensor sensor = new Sensor("1",SensorType.DOOR);
        //when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.NO_ALARM);
        securityService.changeSensorActivationStatus(sensor,false);
        verify(securityRepository,never()).setAlarmStatus(any());
    }
    @Test
            void catDetectedWhileArmedHomeShouldTriggerAlarm(){
        BufferedImage image = new BufferedImage(10,10,BufferedImage.TYPE_INT_RGB);
        when(imageService.imageContainsCat(any(),anyFloat())).thenReturn(true);
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        securityService.processImage(image);
        verify(securityRepository).setAlarmStatus(AlarmStatus.ALARM);
    }
    @Test
            void noCatAndNoActiveSensorsShouldReturnNoAlarm(){
        BufferedImage image = new BufferedImage(10,10,BufferedImage.TYPE_INT_RGB);
        when(imageService.imageContainsCat(any(),anyFloat())).thenReturn(false);
        when(securityRepository.getSensors()).thenReturn(new HashSet<>());
        securityService.processImage(image);
        verify(securityRepository).setAlarmStatus(AlarmStatus.NO_ALARM);
    }
    @Test
            void disarmingSystemShouldSetNoAlarm(){
        securityService.setArmingStatus(ArmingStatus.DISARMED);
        verify(securityRepository).setAlarmStatus(AlarmStatus.NO_ALARM);
    }
    /*
    @Test
            void armingSystemShouldResetSensors(){
        Sensor sensor = new Sensor("1",SensorType.DOOR);
        sensor.setActive(true);
        Set<Sensor> sensors = new HashSet<>();
        sensors.add(sensor);
        when(securityRepository.getSensors()).thenReturn(sensors);
        securityService.setArmingStatus(ArmingStatus.ARMED_HOME);
        verify(securityRepository,atLeastOnce()).updateSensor(any(Sensor.class));

    @Test
            void armedHomeAndCatShouldBeAlarm(){
        BufferedImage image = new BufferedImage(10,10,BufferedImage.TYPE_INT_RGB);
        when(imageService.imageContainsCat(any(),anyFloat())).thenReturn(true);
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        securityService.processImage(image);
        verify(securityRepository).setAlarmStatus(AlarmStatus.ALARM);
    }*/
    //indepth tc
    @Test
    void sensorActivateWhileDisarmedShouldNotChangeAlarm(){
        Sensor sensor = new Sensor("1",SensorType.DOOR);
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.DISARMED);
        securityService.changeSensorActivationStatus(sensor,true);
        verify(securityRepository,never()).setAlarmStatus(any());
    }
    @Test
    void sensorDeactivatedWhileDisarmedShouldNotChangeAlarm(){
        Sensor sensor = new Sensor("1",SensorType.DOOR);
        sensor.setActive(true);
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.DISARMED);
        securityService.changeSensorActivationStatus(sensor,false);
        verify(securityRepository,never()).setAlarmStatus(any());
    }
    @Test
    void pendingAlarmAndAnotherSensorActiveShouldRemainPending(){
        Sensor sensor1 = new Sensor("1",SensorType.DOOR);
        Sensor sensor2 = new Sensor("2",SensorType.WINDOW);
        sensor1.setActive(true);
        sensor2.setActive(true);
        Set<Sensor> sensors = Set.of(sensor1,sensor2);
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.PENDING_ALARM);
        when(securityRepository.getSensors()).thenReturn(sensors);
        securityService.changeSensorActivationStatus(sensor1,false);
        verify(securityRepository,never()).setAlarmStatus(AlarmStatus.NO_ALARM);
    }
    @Test
    void catDetectedWhileArmedAwayShouldNotTriggerAlarm(){
        BufferedImage image = new BufferedImage(10,10,BufferedImage.TYPE_INT_RGB);
        when(imageService.imageContainsCat(any(),anyFloat())).thenReturn(true);
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_AWAY);
        securityService.processImage(image);
        verify(securityRepository,never()).setAlarmStatus(AlarmStatus.ALARM);
    }
    @Test
    void noCatWithActiveSensorShouldNotResetAlarm(){
        BufferedImage image = new BufferedImage(10,10,BufferedImage.TYPE_INT_RGB);
        Sensor sensor = new Sensor("1",SensorType.DOOR);
        sensor.setActive(true);
        when(imageService.imageContainsCat(any(),anyFloat())).thenReturn(false);
        when(securityRepository.getSensors()).thenReturn(Set.of(sensor));
        securityService.processImage(image);
        verify(securityRepository,never()).setAlarmStatus(AlarmStatus.NO_ALARM);
    }
    @Test
    void addSensorShouldDelegateToRepository(){
        Sensor sensor = new Sensor("1",SensorType.DOOR);
        securityService.addSensor(sensor);
        verify(securityRepository).addSensor(sensor);
    }
    @Test
    void removeSensorShouldDelegateToRepository(){
        Sensor sensor = new Sensor("1",SensorType.DOOR);
        securityService.removeSensor(sensor);
        verify(securityRepository).removeSensor(sensor);
    }
    @Test
    void setAlarmStatusShouldNotifyListener(){
        StatusListener listener = mock(StatusListener.class);
        securityService.addStatusListener(listener);
        securityService.setAlarmStatus(AlarmStatus.ALARM);
        verify(listener).notify(AlarmStatus.ALARM);
    }
    @Test
    void removedListenerShouldNotReceiveNotification(){
        StatusListener listener = mock(StatusListener.class);
        securityService.addStatusListener(listener);
        securityService.removeStatusListener(listener);
        securityService.setAlarmStatus(AlarmStatus.ALARM);
        verify(listener,never()).notify(any());
    }
    @Test
    void processImageShouldNotifyCatDetectionListener(){
        BufferedImage image = new BufferedImage(10,10,BufferedImage.TYPE_INT_RGB);
        StatusListener listener = mock(StatusListener.class);
        securityService.addStatusListener(listener);
        when(imageService.imageContainsCat(any(),anyFloat())).thenReturn(true);
        securityService.processImage(image);
        verify(listener).catDetected(true);
    }

    @Test
    void getActiveSensorsShouldReturnOnlyActiveSensors(){
        Sensor active = new Sensor("1",SensorType.DOOR);
        active.setActive(true);
        Sensor inactive = new Sensor("2",SensorType.WINDOW);
        inactive.setActive(false);
        Set<Sensor> sensors = Set.of(active,inactive);
        when(securityRepository.getSensors()).thenReturn(sensors);
        Set<Sensor> res = securityService.getActiveSensors();
        assertEquals(1,res.size());
        assertTrue(res.contains(active));
    }
    @Test
    void setArmingStatusArmedAwayShouldResetSensors(){
        Sensor sensor = new Sensor("1",SensorType.DOOR);
        sensor.setActive(true);
        when(securityRepository.getSensors()).thenReturn(Set.of(sensor));
        securityService.setArmingStatus(ArmingStatus.ARMED_AWAY);
        verify(securityRepository).updateSensor(sensor);
    }
    /*
    @Test
    void pendingAlarmSensorDeactivateWithNoOtherSensorsShouldBecomeNoAlarm(){
        Sensor sensor = new Sensor("1",SensorType.DOOR);
        sensor.setActive(true);
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.PENDING_ALARM);
        when(securityRepository.getSensors()).thenReturn(Set.of(sensor));
        securityService.changeSensorActivationStatus(sensor,false);
        verify(securityRepository).setAlarmStatus(AlarmStatus.NO_ALARM);
    }

     */
    @Test
    void getActiveSensorsShouldReturnEmptySetWhenNoSensorsAreActive(){
        Sensor sensor = new Sensor("1",SensorType.DOOR);
        sensor.setActive(false);
        when(securityRepository.getSensors()).thenReturn(Set.of(sensor));
        assertTrue(securityService.getActiveSensors().isEmpty());
    }
    @Test
    void getAlarmStatusShouldReturnRepositoryValue(){
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.ALARM);
        assertEquals(AlarmStatus.ALARM,securityService.getAlarmStatus());
    }
    @Test
    void getArmingStatusShouldReturnRepositoryValue(){
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        assertEquals(ArmingStatus.ARMED_HOME,securityService.getArmingStatus());
    }
    @Test
    void getSensorsShouldReturnRepositorySensor(){
        Set<Sensor>sensors = new HashSet<>();
        when(securityRepository.getSensors()).thenReturn(sensors);
        assertSame(sensors,securityService.getSensors());
    }
    @Test
    void noCatDetectedArmedHomeAndNoActiveSensorsShouldSetNoALarm(){
        BufferedImage image = new BufferedImage(10,10,BufferedImage.TYPE_INT_RGB);
        when(imageService.imageContainsCat(any(),anyFloat())).thenReturn(false);
        //when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        when(securityRepository.getSensors()).thenReturn(Set.of());
        securityService.processImage(image);
        verify(securityRepository).setAlarmStatus(AlarmStatus.NO_ALARM);
    }
    @Test
    void sensorDeactiveWhenAlarmNotPendingShouldNotChangeAlarm(){
        Sensor sensor = new Sensor("1",SensorType.DOOR);
        sensor.setActive(true);
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.NO_ALARM);
        securityService.changeSensorActivationStatus(sensor,false);
        verify(securityRepository,never()).setAlarmStatus(AlarmStatus.NO_ALARM);
    }
    @Test
    void sensorActiveWhileAlarmAlreadyShouldRemainAlarm(){
        Sensor sensor = new Sensor("1",SensorType.DOOR);
        when(securityRepository.getArmingStatus()).thenReturn(ArmingStatus.ARMED_HOME);
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.ALARM);
        securityService.changeSensorActivationStatus(sensor,true);
        verify(securityRepository,never()).setAlarmStatus(AlarmStatus.PENDING_ALARM);
        verify(securityRepository,never()).setAlarmStatus(AlarmStatus.ALARM);
    }

    @Test
    void armingSystemWithNoSensorsShouldStillSetArmingStatus(){
        when(securityRepository.getSensors()).thenReturn(Set.of());
        securityService.setArmingStatus(ArmingStatus.ARMED_HOME);
        verify(securityRepository).setArmingStatus(ArmingStatus.ARMED_HOME);
    }

    @Test
    void activeSensorActiveAgainWhenNoPendingShouldNotChangeAlarm(){
        Sensor sensor = new Sensor("1",SensorType.DOOR);
        sensor.setActive(true);
        when(securityRepository.getAlarmStatus()).thenReturn(AlarmStatus.NO_ALARM);
        securityService.changeSensorActivationStatus(sensor,true);
        verify(securityRepository,never()).setAlarmStatus(any());
    }
    @Test
    void armingHomeWhenCatAlreadyDetectedShouldSetAlarm(){
        BufferedImage image = new BufferedImage(10,10,BufferedImage.TYPE_INT_RGB);
        when(imageService.imageContainsCat(any(),anyFloat())).thenReturn(true);
        when(securityRepository.getSensors()).thenReturn(Set.of());
        securityService.processImage(image);
        securityService.setArmingStatus(ArmingStatus.ARMED_HOME);
        verify(securityRepository).setAlarmStatus(AlarmStatus.ALARM);
    }
    /*public void shouldAnswerWithTrue()
    {
        assertTrue( true );
    }*/
}
