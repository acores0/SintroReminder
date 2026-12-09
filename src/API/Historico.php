<?php

require_once ("ConexionBD.php");


/**
 * Clase Histórico
 * Gestiona las operaciones con la tabla historico
 */
class Historico{
    private $usuario;
    private $diasTomados;
    private $diasOlvidos;
    private $fechaInicio;
    private $fechaControl;
    private $inr;
    private $conexionBD;

    public function __construct() {
        $this->conexionBD = new ConexionBD();   

        //Array con los parámetros enviados a la función
        $params = func_get_args();

        //Número de parámetros que estoy recibiendo
        $numeroParametros = func_num_args();

        call_user_func_array(array($this, "iniciarAtributos" . $numeroParametros), $params);
    }


    public function iniciarAtributos1($usuario) {
        $this->usuario = $usuario;
    }



    public function iniciarAtributos6($usuario, $diasTomados, $diasOlvidos, $fechaInicio, $fechaControl, $inr) {
        $this->usuario = $usuario;
        $this->diasTomados = $diasTomados;
        $this->diasOlvidos = $diasOlvidos;
        $this->fechaInicio = $fechaInicio;
        $this->fechaControl = $fechaControl;
        $this->inr = $inr;
    }



    /**
     * Método que obtiene los datos de un histórico en concreto
     *
     * @return JSON
     */
    public function obtenerHistorico() {
        if ($this->existeUsuario()){
            try {
                $sql = "select * from historico where usuario = :usuario";
                $sentencia = $this->conexionBD->prepare($sql);
                $sentencia->bindValue(':usuario', $this->usuario);
                $sentencia->execute();

                $arrayDatos = [];
                while ($resultado = $sentencia->fetch(PDO::FETCH_ASSOC)){
                    $datos = [
                        "usuario" => $resultado["usuario"],
                        "diasTomados" => $resultado["dias_tomados"],
                        "diasOlvido" => $resultado["dias_olvidados"],
                        "fechaInicio" => $resultado["fecha_inicio"],
                        "fechaControl" => $resultado["fecha_control"],
                        "inr" => $resultado["inr"]
                    ];

                    array_push($arrayDatos, $datos);
                }

                return json_encode($arrayDatos);
    
            } catch (PDOException $error) {
                die("Error al obtener los datos del registro: $error");
            }
        } else {
            return json_encode(["mensaje" => "Sin datos"]);
        }
    }


    /**
     * Método que guarda los datos del histórico en la base de datos
     *
     * @return void
     */
    public function guardarDatos() {
        if (!$this->existeHistorico()) {
            try {
                $sql = "insert into historico values (:usuario, :fechaInicio, :fechaControl, :diasTomados, :diasOlvidos, :inr)";
                $sentencia = $this->conexionBD->prepare($sql);
                $sentencia->bindValue(':usuario', $this->usuario);
                $sentencia->bindValue(':diasTomados', $this->diasTomados);
                $sentencia->bindValue(':diasOlvidos', $this->diasOlvidos);
                $sentencia->bindValue(':fechaInicio', $this->fechaInicio);
                $sentencia->bindValue(':fechaControl', $this->fechaControl);
                $sentencia->bindValue(':inr', $this->inr);
                $sentencia->execute();

                return ($sentencia->rowCount() > 0) ? json_encode(["mensaje" => "OK"]) : json_encode((["mensaje" => "ERROR"]));

            } catch (PDOException $error) {
                die("Error al guardar los datos del histórico: $error");
            }
        } else {
            return json_encode(["mensaje" => "El histórico existe"]);
        }
    }


    /**
     * Método que comprueba si existe un registro
     *
     * @return Boolean
     */
    private function existeHistorico() {
        try {
            $sql = "select * from historico where usuario = :usuario and fecha_inicio = :fechaInicio";
            $sentencia = $this->conexionBD->prepare($sql);
            $sentencia->bindValue(':usuario', $this->usuario);
            $sentencia->bindValue(':fechaInicio', $this->fechaInicio);
            $sentencia->execute();

            return ($sentencia->rowCount() > 0) ? true : false;

        } catch (PDOException $error) {
            die("Error a comprobar si existe el usuario: $error");
        }
    }


    
    /**
     * Método que comprueba si un usuario tiene históricos
     *
     * @return Boolean
     */
    private function existeUsuario(){
        try{
            $sql = "select * from historico where usuario = :usuario";
            $sentencia = $this->conexionBD->prepare($sql);
            $sentencia->bindValue(':usuario', $this->usuario);
            $sentencia->execute(); 

            return ($sentencia->rowCount() > 0) ? true : false;

        } catch (PDOException $error) {
            die("Error: " . $error->getMessage());
        }

    }

}

?>