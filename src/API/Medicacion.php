<?php
require_once ("ConexionBD.php");


/**
 * Clase medicación
 * Gestiona las operaciones con la tabla medicación
 */
class Medicacion{
    private $usuario;
    private $fecha;
    private $dosis;
    private $tomada;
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


    /**
     * Método que inicia los atributos de la clase
     * @return void
     */
    private function iniciarAtributos4($usuario, $fecha, $dosis, $tomada){
        $this->usuario = $usuario;
        $this->fecha = $fecha;
        $this->dosis = $dosis;

        //Obtener 0 o 1 de un booleano
        $this->tomada = ($tomada) ? 1 : 0;
    }


    /**
     * Método que obtiene la medicación de un usuario
     *
     * @return void
     */
    public function obtenerMedicacionUsuario(){
        if ($this->existeUsuario()){
            try{
                $sql = "select * from medicacion where usuario = :usuario order by fecha asc";
                $sentencia = $this->conexionBD->prepare($sql);
                $sentencia->bindValue(':usuario', $this->usuario);
                $sentencia->execute();

                if ($sentencia->rowCount() > 0){
                    $arrayResultados = [];
                    while ($resultado = $sentencia->fetch(PDO::FETCH_ASSOC)){
                        $array = [
                            "usuario" => $resultado['usuario'],
                            "fecha" => $resultado['fecha'],
                            "dosis" => $resultado["dosis"],
                            "tomada" => (bool) $resultado["tomada"]
                        ];

                        array_push($arrayResultados, $array);
                    }

                    return json_encode($arrayResultados); 

                } else {
                    return json_encode(["mensaje" => "Sin datos"]);
                }

            } catch (PDOException $error){
                die("Error al obtener el usuario: $error");
            }
        }
    }


    /**
     * Método que almacena un usuario en la base de datos
     *
     * @return void
     */
    public function guardarMedicacion(){
        if (!$this->existeMedicacion()){
            try{
                $sql = "insert into medicacion values (:usuario, :fecha, :dosis, :tomada)";
                $sentencia = $this->conexionBD-> prepare($sql);
                $sentencia->bindValue(':usuario', $this->usuario);
                $sentencia->bindValue(':fecha', $this->fecha);
                $sentencia->bindValue(':dosis', $this->dosis);
                $sentencia->bindValue(':tomada', $this->tomada);
                $sentencia->execute();
                
            } catch (PDOException $error){
                return json_encode(["mensaje" => $error->getMessage()]);
            }

            return ($sentencia->rowCount() > 0) ? json_encode(["mensaje" => "OK"]) : json_encode(["mensaje" => "ERROR"]);
            
        } else {
            return json_encode(["mensaje" => "EXISTE"]);
        }
    }


    /**
     * Método que actualiza los datos de una medicación
     *
     * @param String $fechaNueva
     * @return void
     */
    public function actualizarMedicacion($fechaNueva){
        if ($this->existeMedicacion()){
            try {
                $sql = "update medicacion set fecha = :fechaNueva, dosis = :dosis, tomada = :tomada where usuario = :usuario and fecha = :fechaAntigua";
                $sentencia = $this->conexionBD-> prepare($sql);
                $sentencia->bindValue(':fechaNueva', $fechaNueva);
                $sentencia->bindValue(':dosis', $this->dosis);
                $sentencia->bindValue(':tomada', $this->tomada);
                $sentencia->bindValue(':usuario', $this->usuario);
                $sentencia->bindValue(':fechaAntigua', $this->fecha);
                $sentencia->execute();

                return ($sentencia->rowCount() > 0) ? json_encode(["mensaje" => "OK"]) : json_encode(["mensaje" => "SIN ACTUALIZAR"]);

            } catch (PDOException $error) {
                die("Error al actualizar la medicación: $error");
            }
           
        }
       
    }


    /**
     * Método que elimina la medicación de un usuario
     *
     * @return void
     */
    public function eliminarMedicacion(){
        if ($this->existeUsuario()){
            try {
                $sql = "delete from medicacion where usuario = :usuario";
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
     * Método que comprueba si el usuario existe en la base de datos
     *
     * @return Boolean
     */
    private function existeMedicacion(){
        try{
            $sql = "select * from medicacion where usuario = :usuario and fecha = :fecha";
            $sentencia = $this->conexionBD->prepare($sql);
            $sentencia->bindValue(':usuario', $this->usuario);
            $sentencia->bindValue(':fecha', $this->fecha);
            $sentencia->execute();
        } catch (PDOException $error){
            echo $error;
        }

        return ($sentencia->rowCount() > 0) ? true : false; 
    }



    /**
     * Método que comprueba si un usuario tiene medicación en la base de datos
     *
     * @return Boolean
     */
    private function existeUsuario(){
        try{
            $sql = "select * from medicacion where usuario = :usuario";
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