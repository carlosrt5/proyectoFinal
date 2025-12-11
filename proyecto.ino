#include <Servo.h>
#include <IRremote.h>

const int PIN_BUZZER = 2;
const int PIN_IR_RECEIVE = 3;
const int PIN_SERVO = 4;
const int PIN_LDR = A0;

Servo miServo;
int pos = 0;           
int valorLuz = 0;      
int umbralLuz = 400;   
bool modoManual = false; 
unsigned long tiempoAnterior = 0; 

void setup() {
  Serial.begin(9600); 
  miServo.attach(PIN_SERVO);
  miServo.write(0);
  pinMode(PIN_BUZZER, OUTPUT);
  IrReceiver.begin(PIN_IR_RECEIVE, ENABLE_LED_FEEDBACK);
  Serial.println("INICIO");
}

void loop() {
  
  if (Serial.available() > 0) {
    char orden = Serial.read();
    if (orden == '1') {
      modoManual = true; 
      barridoServo(); 
    }
    else if (orden == '2') {
      tone(PIN_BUZZER, 1000);
      delay(300);
      noTone(PIN_BUZZER);
    }
    else if (orden == '3') {
      modoManual = false; 
    }
  }

  
  if (!modoManual) {
    verificarIR();
    
    valorLuz = analogRead(PIN_LDR);
    
    if (valorLuz < umbralLuz) {
      
       Serial.println("OSCURIDAD");
       barridoServo();
    } else {
       if(miServo.read() > 5) miServo.write(0);
       
       
       if (millis() - tiempoAnterior > 500) {
          Serial.println("ESPERANDO"); 
          tiempoAnterior = millis();
       }
    }
  }
}

void barridoServo() {
   
    if(!modoManual) Serial.println("MOVIENDO"); 

    for (pos = 0; pos <= 180; pos += 2) { 
      miServo.write(pos);              
      delay(10); 
      if(!modoManual) verificarIR(); 
    }
    for (pos = 180; pos >= 0; pos -= 2) { 
      miServo.write(pos);              
      delay(10);
      if(!modoManual) verificarIR();
    }
}

void verificarIR() {
  if (IrReceiver.decode()) {
    if(!modoManual) Serial.println("ALARMA"); 
    
    tone(PIN_BUZZER, 2000); 
    delay(100);             
    noTone(PIN_BUZZER);     
    IrReceiver.resume();
  }
  
}