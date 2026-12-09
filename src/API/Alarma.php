<?php

require_once ("ConexionBD.php");


/**
 * Clase Alarma
 * Gestiona las operaciones con la tabla alarmas
 */
class Alarma{
    private $usuario;
    private $hora;
    private $sonido;
    private $vibrar;
    private $activa;
    private $descripcion;
    private $conexionBD;

    public function __construct(){
        $this->conexionBD = new ConexionBD();   

        //Array con los parámetros enviados a la función
        $params = func_get_args();

        //Número de parámetros que estoy recibiendo
        $numeroParametros = func_num_args();

        call_user_func_array(array($this, "iniciarAtributos" . $numeroParametros), $params);
    }

    public function iniciarAtributos1($usuario){
        $this->usuario = $usuario;
    }
   
    public function iniciarAtributos6($usuario, $hora, $sonido, $vibrar, $activa, $descripcion){
        $this->usuario = $usuario;
        $this->hora = $hora;
        $this->sonido = $sonido;
        $this->vibrar = ($vibrar) ? 1 : 0;
        $this->activa = ($activa) ? 1 : 0;
        $this->descripcion = $descripcion;
    }

    /**
     * Método que obtiene las alarmas de un usuario
     *
     * @return JSON
     */
    public function obtenerAlarmas(){
        if ($this->existeUsuario()){
            try{
                $sql = "select * from alarmas where usuario = :usuario";
                $sentencia = $this->conexionBD->prepare($sql);
                $sentencia->bindValue(":usuario", $this->usuario);
                $sentencia->execute();

                if ($sentencia->rowCount() > 0){
                    $arrayResultados = [];
                    while ($resultado = $sentencia->fetch(PDO::FETCH_ASSOC)){
                        $array = [
                            "usuario" => $resultado['usuario'],
                            "hora" => $resultado['hora'],
                            "sonido" => $resultado["sonido"],
                            "isVibrar" => (bool) $resultado["vibrar"],
                            "isActiva" => (bool) $resultado["activa"],
                            "descripcion" => $resultado["descripcion"]
                        ];

                        array_push($arrayResultados, $array);
                    }

                    return json_encode($arrayResultados); 
                }

            } catch (PDOException $error){
                die("Error al obtener las alarmas del usuario: $error");
            }

        } else {
            json_encode(["mensaje" => "Sin datos"]);
        }
    }



    /**
     * Método que guarda una alarma
     *
     * @return JSON
     */
    public function guardarAlarma(){
        if(!$this->existeAlarma()){
            try {
                $sql = "insert into alarmas values (:usuario, :hora, :sonido, :vibrar, :activa, :descripcion)";
                $sentencia = $this->conexionBD-> prepare($sql);
                $sentencia->bindValue(':usuario', $this->usuario);
                $sentencia->bindValue(':hora', $this->hora);
                $sentencia->bindValue(':sonido', $this->sonido);
                $sentencia->bindValue(':vibrar', $this->vibrar);
                $sentencia->bindValue(':activa', $this->activa);
                $sentencia->bindValue(':descripcion', $this->descripcion);
                $sentencia->execute();

                return ($sentencia->rowCount() > 0)  ? json_encode(["mensaje" => "OK"]) : json_encode(["mensaje" => "ERROR"]);
                
            } catch (PDOException $error) {
                die("Error al guardar la alarma: $error");
            }
        }
        
    }



    /**
     * Método que actualiza los valores de una nueva alarma
     *
     * @param String $horaNueva
     * @return void
     */
    public function actualizarAlarma($horaNueva){
        if ($this->existeAlarma()){
            try{
                $sql = "update alarmas set hora = :horaNueva, sonido = :sonido, vibrar = :vibrar, activa = :activa, descripcion = :descripcion where usuario = :usuario and hora = :horaAntigua";
                $sentencia = $this->conexionBD-> prepare($sql);
                $sentencia->bindValue(':horaNueva', $horaNueva);
                $sentencia->bindValue(':sonido', $this->sonido);
                $sentencia->bindValue(':vibrar', $this->vibrar);
                $sentencia->bindValue(':activa', $this->activa);
                $sentencia->bindValue(':descripcion', $this->descripcion);
                $sentencia->bindValue(':usuario', $this->usuario);
                $sentencia->bindValue(':horaAntigua', $this->hora);
                $sentencia->execute();

                return ($sentencia->rowCount() > 0) ? json_encode(["mensaje" => "actualizado"]) : json_encode(["mensaje" => "Sin actualizar"]);
            
            } catch (PDOException $error) {
                die("Error al actualizar la alarma: $error");
            }
        }
       
    }


    /**
     * Método que elimina una alarma
     *
     * @return JSON
     */
    public function eliminarAlarma(){
       if ($this->existeAlarma()){
            try {
                $sql = "delete alarmas where usuario = :usuario and hora = :hora";
                $sentencia = $this->conexionBD-> prepare($sql);
                $sentencia->bindValue(':usuario', $this->usuario);
                $sentencia->bindValue(':hora', $this->hora);
                $sentencia->execute();

                return ($sentencia->rowCount() > 0) ? json_encode(["mensaje" => "BORRADO"]) : json_encode(["mensaje" => "ERROR"]);

            } catch (PDOException $error) {
                die("Error al borrar la alarma: $error");
            }
       }
        
    }


    /**
     * Método que comprueba si un usuario tiene alarmas
     *
     * @return Boolean
     */
    private function existeUsuario(){
        try{
            $sql = "select * from alarmas where usuario = :usuario";
            $sentencia = $this->conexionBD->prepare($sql);
            $sentencia->bindValue(':usuario', $this->usuario);
            $sentencia->execute(); 

            return ($sentencia->rowCount() > 0) ? true : false;

        } catch (PDOException $error) {
            die("Error: " . $error->getMessage());
        }

    }


    /**
     * Método que comprueba si existe una alarma
     *
     * @return Boolean
     */
    private function existeAlarma(){
        try {
            $sql = "select * from alarmas where usuario = :usuario and hora = :hora";
            $sentencia = $this->conexionBD->prepare($sql);
            $sentencia->bindValue(':usuario', $this->usuario);
            $sentencia->bindValue(':hora', $this->hora);
            $sentencia->execute();

            return ($sentencia->rowCount() > 0) ? true : false;

        } catch (PDOException $error) {
            die("Error al comprobar si existe una alarma: $error");
        }
    }
}

?>