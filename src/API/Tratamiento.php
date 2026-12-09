<?php
require_once ("ConexionBD.php");

/**
 * Clase Tratamiento
 * Gestiona las operaciones con la tabla tratamiento
 */
class Tratamiento {
    private $usuario;
    private $fechaInicio;
    private $fechaControl;
    private $inr;
    private $conexionBD;



    public function __construct(){
        $this->conexionBD = new ConexionBD();   

        //Array con los parámetros enviados a la función
		$params = func_get_args();

		//Número de parámetros que estoy recibiendo
		$numeroParametros = func_num_args();

        call_user_func_array(array($this, "iniciarAtributos" . $numeroParametros), $params);
    }


    private function iniciarAtributos1($usuario){
        $this->usuario = $usuario;
    }

    private function iniciarAtributos4($usuario, $fechaInicio, $fechaControl, $inr){
        $this->usuario = $usuario;
        $this->fechaInicio = $fechaInicio;
        $this->fechaControl = $fechaControl;
        $this->inr = $inr;
    }


    /**
     * Método que inicia los atributos de la clase
     * @return void
     */
    private function iniciarAtributos6($usuario, $fechaInicio, $fechaControl, $inr, $diasOlvido, $diasTomados){
        $this->usuario = $usuario;
        $this-> $fechaInicio = $fechaInicio;
        $this-> $fechaControl = $fechaControl;
        $this-> $inr = $inr;
        $this-> $diasOlvido = $diasOlvido;
        $this-> $diasTomados = $diasTomados;
    }


    /**
     * Método que obtiene el tratamiento de un usuario
     *
     * @return void
     */
    public function obtenerTratamiento(){
        if ($this->existeTratamiento()){
            try {
                $sql = "select fecha_inicio, fecha_control, inr from tratamiento where usuario = :usuario";
                $sentencia = $this->conexionBD->prepare($sql);
                $sentencia->bindValue(':usuario', $this->usuario);
                $sentencia->execute();

                while ($resultado = $sentencia->fetch(PDO::FETCH_ASSOC)){
                    $fecha = new DateTime($resultado["fecha_control"], new DateTimeZone("UTC"));
                    return json_encode([
                            "fechaInicio" => $resultado["fecha_inicio"],
                            "fechaControl" => $fecha->format("Y-m-d H:i:s"),
                            "inr" => $resultado["inr"]
                    ]);

                }
                
            } catch (PDOException $error) {
                die("Error al obtener los datos del tratamiento del usuario $error");
            }
        }
    }
           


    /**
     * Método que almacena un usuario en la base de datos
     *
     * @return void
     */
    public function guardarTratamiento(){
        if (!$this->existeTratamiento()){
            try{
                $sql = "insert into tratamiento (usuario, fecha_inicio, fecha_control, inr) values (:usuario, :fechaInicio, :fechaControl, :inr)";
                $sentencia = $this->conexionBD-> prepare($sql);
                $sentencia->bindValue(':usuario', $this->usuario);
                $sentencia->bindValue(':fechaInicio', $this->fechaInicio);
                $sentencia->bindValue(':fechaControl', $this->fechaControl);
                $sentencia->bindValue(':inr', $this->inr);
                $sentencia->execute();

                return ($sentencia->rowCount() > 0) ? json_encode(["mensaje" => "OK"]) : json_encode(["mensaje" => "ERROR"]);

            } catch (PDOException $error){
                return json_encode(["mensaje" => $error->getMessage()]);
            }
          
        } else {
            return json_encode(["mensaje" => "EXISTE"]);
        }
    }



    /**
     * Método que almacena las fechas de un usuario
     *
     * @return void
     */
    public function guardarFechas(){
        if (!$this->existeTratamiento()){
            try{
                $sql = "insert into tratamiento (usuario, fecha_inicio, fecha_control) values (:usuario, :fechaInicio, :fechaControl)";
                $sentencia = $this->conexionBD-> prepare($sql);
                $sentencia->bindValue(':usuario', $this->usuario);
                $sentencia->bindValue(':fechaInicio', $this->fechaInicio);
                $sentencia->bindValue(':fechaControl', $this->fechaControl);
                $sentencia->execute();

                return ($sentencia->rowCount() > 0) ? json_encode(["mensaje" => "OK"]) : json_encode(["mensaje" => "ERROR"]);

            } catch (PDOException $error){
                return json_encode(["mensaje" => $error->getMessage()]);
            }
          
        } else {
            return json_encode(["mensaje" => "EXISTE"]);
        }
    }


    /**
     * Método que actualiza las fechas y el inr del tratamiento de un usuario
     *
     * @return void
     */
    public function actualizarDatos(){
        if ($this->existeTratamiento()){
            try {
                $sql = "update tratamiento set fecha_inicio = :fechaInicio, fecha_control = :fechaControl, inr = :inr where usuario = :usuario";
                $sentencia = $this->conexionBD-> prepare($sql);
                $sentencia->bindValue(':fechaInicio', $$this->fechaInicio);
                $sentencia->bindValue(':fechaControl', $this->fechaControl);
                $sentencia->bindValue(':inr', $this->inr);
                $sentencia->bindValue(':usuario', $this->usuario);
                $sentencia->execute();

                return ($sentencia->rowCount() > 0) ? json_encode(["mensaje" => "OK"]) : json_encode(["mensaje" => "SIN ACTUALIZAR"]);

            } catch (PDOException $error) {
                die("Error al actualizar las fechas del tratamiento: $error");
            }
           
        }
    }



    /**
     * Método que actualiza los dias olvidados y tomados de un tratamiento
     *
     * @return void
     */
    public function actualizarDias(){
        if ($this->existeTratamiento()){
            try {
                $sql = "update tratamiento set dias_olvido = :diasOlvido, dias_tomados = :diasTomados where usuario = :usuario";
                $sentencia = $this->conexionBD-> prepare($sql);
                $sentencia->bindValue(':diasOlvido', $$this->fechaInicio);
                $sentencia->bindValue(':diasTomados', $this->fechaControl);
                $sentencia->bindValue(':usuario', $this->usuario);
                $sentencia->execute();

                return ($sentencia->rowCount() > 0) ? json_encode(["mensaje" => "OK"]) : json_encode(["mensaje" => "SIN ACTUALIZAR"]);

            } catch (PDOException $error) {
                die("Error al actualizar las fechas del tratamiento: $error");
            }
           
        }
    }




    
    /**
     * Método que elimina el tratamiento de un usuario
     *
     * @return void
     */
    public function eliminarTratamiento(){
        if ($this->existeTratamiento()){
            try {
                $sql = "delete from tratamiento where usuario = :usuario";
                $sentencia = $this->conexionBD-> prepare($sql);
                $sentencia->bindValue(':usuario', $this->usuario);
                $sentencia->execute();

                return ($sentencia->rowCount() > 0) ? json_encode(["mensaje" => "BORRADO"]) : json_encode(["mensaje" => "NO HAY DATOS"]);

            } catch (PDOException $error) {
                die("Error al borrar la medicación: $error");
            }
        }
    }




    

    /**
     * Método que comprueba si un usuario ya tiene un tratamiento
     *
     * @return void
     */
    private function existeTratamiento(){
        try{
            $sql = "select * from tratamiento where usuario = :usuario";
            $sentencia = $this->conexionBD->prepare($sql);
            $sentencia->bindValue(':usuario', $this->usuario);
            $sentencia->execute(); 

        } catch (PDOException $error) {
            die("Error: " . $error->getMessage());
        }

        return ($sentencia->rowCount() > 0) ? true : false;
    }



}

?>