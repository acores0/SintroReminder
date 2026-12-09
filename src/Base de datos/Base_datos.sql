CREATE SCHEMA sintroreminder;

CREATE  TABLE sintroreminder.usuarios ( 
	telefono             CHAR(9)   COLLATE utf8mb4_general_ci NOT NULL   PRIMARY KEY,
	codigo               CHAR(9)   COLLATE utf8mb4_general_ci NOT NULL   
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE  TABLE sintroreminder.alarmas ( 
	usuario              CHAR(9)   COLLATE utf8mb4_general_ci NOT NULL   ,
	hora                 CHAR(8)   COLLATE utf8mb4_general_ci NOT NULL   ,
	sonido               VARCHAR(50)   COLLATE utf8mb4_general_ci NOT NULL   ,
	vibrar               TINYINT    NOT NULL   ,
	activa               TINYINT    NOT NULL   ,
	descripcion          VARCHAR(30)   COLLATE utf8mb4_general_ci    ,
	CONSTRAINT pk_alarmas PRIMARY KEY ( usuario, hora ),
	CONSTRAINT fk_alarmas_usuarios FOREIGN KEY ( usuario ) REFERENCES sintroreminder.usuarios( telefono ) ON DELETE CASCADE ON UPDATE CASCADE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE  TABLE sintroreminder.historico ( 
	usuario              CHAR(9)   COLLATE utf8mb4_general_ci NOT NULL   ,
	fecha_inicio         DATE    NOT NULL   ,
	fecha_control        DATE    NOT NULL   ,
	dias_tomados         INT    NOT NULL   ,
	dias_olvidados       INT    NOT NULL   ,
	inr                  DECIMAL(4,2)    NOT NULL   ,
	CONSTRAINT pk_historico PRIMARY KEY ( usuario, fecha_inicio ),
	CONSTRAINT fk_historico_usuarios FOREIGN KEY ( usuario ) REFERENCES sintroreminder.usuarios( telefono ) ON DELETE CASCADE ON UPDATE CASCADE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE  TABLE sintroreminder.medicacion ( 
	usuario              CHAR(9)   COLLATE utf8mb4_general_ci NOT NULL   ,
	fecha                DATE    NOT NULL   ,
	dosis                INT    NOT NULL   ,
	tomada               TINYINT    NOT NULL   ,
	CONSTRAINT pk_medicacion PRIMARY KEY ( usuario, fecha ),
	CONSTRAINT fk_medicacion_usuarios FOREIGN KEY ( usuario ) REFERENCES sintroreminder.usuarios( telefono ) ON DELETE CASCADE ON UPDATE CASCADE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE  TABLE sintroreminder.tratamiento ( 
	usuario              CHAR(9)   COLLATE utf8mb4_general_ci NOT NULL   PRIMARY KEY,
	fecha_inicio         DATE    NOT NULL   ,
	fecha_control        CHAR(20)   COLLATE utf8mb4_general_ci NOT NULL   ,
	inr                  DECIMAL(4,2)  DEFAULT (_utf8mb4'0.00')  NOT NULL   ,
	CONSTRAINT fk_tratamento_usuarios FOREIGN KEY ( usuario ) REFERENCES sintroreminder.usuarios( telefono ) ON DELETE CASCADE ON UPDATE CASCADE
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

ALTER TABLE sintroreminder.usuarios COMMENT 'Tabla que almacena los usuarios de la aplicación';

ALTER TABLE sintroreminder.usuarios MODIFY telefono CHAR(9)  NOT NULL   COMMENT 'Campo que almacena el número de teléfono del usuario.';

ALTER TABLE sintroreminder.usuarios MODIFY codigo CHAR(9)  NOT NULL   COMMENT 'Campo que almacena el código del usuario';

ALTER TABLE sintroreminder.alarmas COMMENT 'Campo que almacena las alarmas de los usuarios';

ALTER TABLE sintroreminder.alarmas MODIFY usuario CHAR(9)  NOT NULL   COMMENT 'Campo que almacena el usuario al que pertenece la alarma.';

ALTER TABLE sintroreminder.alarmas MODIFY hora CHAR(8)  NOT NULL   COMMENT 'Campo que almacena la hora de la alarma.';

ALTER TABLE sintroreminder.alarmas MODIFY sonido VARCHAR(50)  NOT NULL   COMMENT 'Campo que almacena el sonido que se va a reproducir al activarse la alarma.';

ALTER TABLE sintroreminder.alarmas MODIFY vibrar TINYINT  NOT NULL   COMMENT 'Campo que almacena si al activarse la alarma el móvil debe vibrar o no.';

ALTER TABLE sintroreminder.alarmas MODIFY activa TINYINT  NOT NULL   COMMENT 'Campo que indica si una alarma está activa o no.';

ALTER TABLE sintroreminder.alarmas MODIFY descripcion VARCHAR(30)     COMMENT 'Campo que almacena la descripción de la alarma.';

ALTER TABLE sintroreminder.historico COMMENT 'Tabla que almacena los datos del histórico de los usuarios.';

ALTER TABLE sintroreminder.historico MODIFY usuario CHAR(9)  NOT NULL   COMMENT 'Campo que almacena el usuario al que pertenece el histórico.';

ALTER TABLE sintroreminder.historico MODIFY fecha_inicio DATE  NOT NULL   COMMENT 'Campo que almacena la fecha de inicio del tratamiento.';

ALTER TABLE sintroreminder.historico MODIFY fecha_control DATE  NOT NULL   COMMENT 'Campo que almacena la fecha de control del tratamiento.';

ALTER TABLE sintroreminder.historico MODIFY dias_tomados INT  NOT NULL   COMMENT 'Campo que almacena el número de días que el usuario tomó la medicación durante el tratamiento.';

ALTER TABLE sintroreminder.historico MODIFY dias_olvidados INT  NOT NULL   COMMENT 'Campo que almacena el número de días que el usuario olvidó tomar la medicación durante el tratamiento.';

ALTER TABLE sintroreminder.historico MODIFY inr DECIMAL(4,2)  NOT NULL   COMMENT 'Campo que almacena el valor de INR.';

ALTER TABLE sintroreminder.medicacion COMMENT 'Tabla que almacena los datos de la medicación.';

ALTER TABLE sintroreminder.medicacion MODIFY usuario CHAR(9)  NOT NULL   COMMENT 'Campo que almacena el usuario al que pertenece la medicación';

ALTER TABLE sintroreminder.medicacion MODIFY fecha DATE  NOT NULL   COMMENT 'Campo que almacena la fecha de la dosis.';

ALTER TABLE sintroreminder.medicacion MODIFY dosis INT  NOT NULL   COMMENT 'Campo que almacena la dosis de la medicación.';

ALTER TABLE sintroreminder.medicacion MODIFY tomada TINYINT  NOT NULL   COMMENT 'Campo que almacena si el usuario tomó o no la medicación.';

ALTER TABLE sintroreminder.tratamiento COMMENT 'Tabla que almacena los datos del tratamiento de los usuarios.';

ALTER TABLE sintroreminder.tratamiento MODIFY usuario CHAR(9)  NOT NULL   COMMENT 'Campo que almacena o usuario ao pertence o tratamento.';

ALTER TABLE sintroreminder.tratamiento MODIFY fecha_inicio DATE  NOT NULL   COMMENT 'Campo que almacena la fecha de inicio del tratamiento.';

ALTER TABLE sintroreminder.tratamiento MODIFY fecha_control CHAR(20)  NOT NULL   COMMENT 'Campo que almacena la fecha y hora del control del tratamiento.';

ALTER TABLE sintroreminder.tratamiento MODIFY inr DECIMAL(4,2)  NOT NULL DEFAULT (_utf8mb4'0.00')  COMMENT 'Campo que almacena el valor de INR del tratamiento.';

