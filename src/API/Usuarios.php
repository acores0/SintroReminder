<?php

require_once ("ConexionBD.php");

/**
 * Clase Usuarios
 * Gestiona las operaciones con la tabla Usuarios
 */
class Usuarios{
    private $telefono;
    private $codigo;
    private $conexionBD;

    public function __construct(){
        $this->conexionBD = new ConexionBD();   

        //Array con los parámetros enviados a la función
		$params = func_get_args();

		//Número de parámetros que estoy recibiendo
		$numeroParametros = func_num_args();

        call_user_func_array(array($this, "iniciarAtributos" . $numeroParametros), $params);
    }

    /**
     * cMétodo que inicializa los atributos
     *
     * @param String $telefono
     * @return void
     */
    private function iniciarAtributos1($telefono){
        $this->telefono = $telefono;
    }


    /**
     * Método que inicializa los atributos
     *
     * @param String $telefono
     * @param String $codigo
     * @return void
     */
    private function iniciarAtributos2($telefono, $codigo){
        $this->telefono = $telefono;
        $this->codigo = $codigo;;
    }


    /**
     * Método que obtiene los datos de todos los usuarios
     *
     * @return void
     */
    public function obtenerUsuarios(){
        $sql = "select * from usuarios";
        $sentencia = $this->conexionBD->query($sql);
        $sentencia->execute();

        return $sentencia->fetchAll(PDO::FETCH_ASSOC);
    }


    /**
     * Método que obtiene los datos de un usuario en concreto
     *
     * @return void
     */
    public function obtenerUsuario(){
        if ($this->existeUsuario()){
           try{
                $sql = "select * from usuarios where telefono = :telefono";
                $sentencia = $this->conexionBD->prepare($sql);
                $sentencia->bindValue(':telefono', $this->telefono);
                $sentencia->execute();
            } catch (PDOException $error){
                die("Error al obtener el usuario: $error");
            }

            return $sentencia->fetchAll(PDO::FETCH_ASSOC); 
        }
    }


    /**
     * Método que almacena un usuario en la base de datos
     * @param Tratamiento $tratamiento
     */
    public function guardarUsuario(){
        if (!$this->existeUsuario()){
            try{
                $sql = "insert into usuarios values (:telefono, :codigo)";
                $sentencia = $this->conexionBD-> prepare($sql);
                $sentencia->bindValue(':telefono', $this->telefono);
                $sentencia->bindValue(':codigo', $this->codigo);
                $sentencia->execute();

                return  ($sentencia->rowCount() > 0) ? ["mensaje" => "GUARDADO", "" => ""] : ["mensaje" => "ERROR", "" => ""];

            } catch (PDOException $error){
                return ["mensaje" => $error->getMessage()];
            }

            
        } else {
            $usuario = $this->obtenerUsuario();
            return ["mensaje" => "EXISTE", "datos" => $usuario[0]];
        }
    }


    /**
     * Método que almacena la fecha de inicio del tratamiento o de control
     * @param String $peticion Tipo de peticion
     * @param String $fecha Fecha a guardar
     *
     * @return void
     */
    public function guardarFecha($peticion, $fecha){
        if ($this->existeUsuario()){
            switch ($peticion) {
                case "insertarFechaInicio": 
                    $sql = "update usuarios set fecha_inicio = :fecha where telefono = :usuario";
                    break;     
                    
                case "insertarFechaControl":
                    $sql = "update usuarios set fecha_control = :fecha where telefono = :usuario";
                    break;
            }

            try {
                $sentencia = $this->conexionBD->prepare($sql);
                $sentencia->bindValue(":fecha", $fecha);
                $sentencia->bindValue(":usuario", $this->telefono);
                $sentencia->execute();
                return ($sentencia->rowCount() == 1) ? json_encode(["mensaje" => "OK"]) : json_encode(["mensaje" => "No actualizado"]);

            } catch (PDOException $error) {
                die("Error al $peticion: $error");
            }
        }
    }


    /**
     * Método que comprueba los datos de un usuario
     *
     * @return Boolean
     */
    public function comprobarUsuario(){
        try{
            $sql = "select * from usuarios where telefono = :telefono and codigo = :codigo";
            $sentencia = $this->conexionBD->prepare($sql);
            $sentencia->bindValue(':telefono', $this->telefono);
            $sentencia->bindValue(':codigo', $this->codigo);
            $sentencia->execute();

            return ($sentencia->rowCount() > 0) ? json_encode(["mensaje" => "OK"]) : json_encode(["mensaje" => "INCORRECTO"]); 

        } catch (PDOException $error){
            echo $error;
        }        
    }



    /**
     * Método que edita los datos de un usuario
     *
     * @return INT
     */
    public function editarUsuario(){
        $sql = "update usuarios set telefono = :telefono, codigo = :codigo where telefono = :telefono)";
        $sentencia = $this->conexionBD-> prepare($sql);
        $sentencia->bindValue(':telefono', $this->telefono);
        $sentencia->bindValue(':codigo', $this->codigo);
        $sentencia->execute();

        return $sentencia->rowCount();
    }



    /**
     * Método que elimina un usuario
     *
     * @return INT
     */
    public function eliminarUsuario(){
        $sql = "delete usuarios where telefono = :telefono";
        $sentencia = $this->conexionBD-> prepare($sql);
        $sentencia->bindValue(':telefono', $this->telefono);
        $sentencia->execute();

        return $sentencia->rowCount();
    }


    /**
     * Método que comprueba si el usuario existe en la base de datos
     *
     * @return Boolean
     */
    private function existeUsuario(){
        try{
            $sql = "select * from usuarios where telefono = :telefono";
            $sentencia = $this->conexionBD->prepare($sql);
            $sentencia->bindValue(':telefono', $this->telefono);
            $sentencia->execute();

             return ($sentencia->rowCount() > 0) ? true : false; 

        } catch (PDOException $error){
            echo die("Error al comprobar si existe un usuario: $error");
        }     
    }

}

?>