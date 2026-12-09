<?php
require_once("Usuarios.php");
require_once("Medicacion.php");
require_once("Alarma.php");
require_once ("Historico.php");
require_once ("Tratamiento.php");


if (filter_input(INPUT_GET, "peticion")){
    $datos = json_decode(file_get_contents("php://input"), true);

    switch(filter_input(INPUT_GET, "peticion")){
        case "obtenerDatosUsuario":
            $usuario = new Usuarios($datos["telefono"], $datos["codigo"]);
            echo $usuario->obtenerUsuario();
            break;

        case "obtenerMedicacion":
            $medicacion = new Medicacion(filter_input(INPUT_GET, "usuario"));
            echo $medicacion->obtenerMedicacionUsuario();
            break;

        case "obtenerTratamiento":
            $tratamiento = new Tratamiento(filter_input(INPUT_GET, "usuario"));
            echo $tratamiento->obtenerTratamiento();
            break;

        case "obtenerAlarmas":
            $alarmas = new Alarma(filter_input(INPUT_GET, "usuario"));
            echo $alarmas->obtenerAlarmas();
            break;

        case "obtenerHistorico":
            $usuario = filter_input(INPUT_GET, "usuario");
            $historico = new Historico($usuario);
            echo $historico->obtenerHistorico();
            break;

        case "insertarAlarma":
            $alarma = new Alarma($datos["usuario"], $datos["hora"], $datos["sonido"], $datos["isVibrar"], $datos["isActiva"], $datos["descripcion"]);
            echo $alarma->guardarAlarma();
            break;

        case "insertarUsuario":
            $usuario = new Usuarios($datos["telefono"], $datos["codigo"]);
            echo json_encode($usuario->guardarUsuario());
            break;

        case "insertarMedicacion":
            $medicacion = new Medicacion($datos["usuario"], $datos["fecha"], $datos["dosis"], $datos["tomada"]);
            echo $medicacion->guardarMedicacion();
            break;

        case "insertarTratamiento":
            $tratamiento = new Tratamiento($datos["usuario"], $datos["fechaInicio"], $datos["fechaControl"], $datos["inr"]);
            echo $tratamiento->guardarTratamiento();
            break;     

        case "insertarHistorico":
            $historico = new Historico($datos["usuario"], $datos["diasTomados"], $datos["diasOlvido"], $datos["fechaInicio"], $datos["fechaControl"], $datos["inr"]);
            echo $historico->guardarDatos();
            break;
            
        case "actualizarAlarma":
            $alarma = new Alarma($datos["usuario"], $datos["horaAntigua"], $datos["sonido"], $datos["isVibrar"], $datos["isActiva"], $datos["descripcion"]);
            echo $alarma->actualizarAlarma($datos["hora"]);
            break;

        case "actualizarMedicacion":
            $medicacion = new Medicacion($datos["usuario"], $datos["fechaAntigua"], $datos["dosis"], $datos["tomada"]);
            echo $medicacion->actualizarMedicacion($datos["fechaNueva"]);
            break;

        case "comprobarUsuario":
            $usuario = new Usuarios($datos["telefono"], $datos["codigo"]);
            echo $usuario->comprobarUsuario();
            break;

        case "eliminarAlarma":
            $alarma = new Alarma($datos["usuario"], $datos["hora"], $datos["sonido"], $datos["isVibrar"], $datos["isActiva"]);
            echo $alarma->eliminarAlarma();
            break;

        case "eliminarMedicacion":
            $medicacion = new Medicacion(filter_input(INPUT_GET, "usuario"));
            echo $medicacion->eliminarMedicacion();
            break;

        case "eliminarTratamiento":
            $tratamiento = new Tratamiento(filter_input(INPUT_GET, "usuario"));
            echo $tratamiento->eliminarTratamiento();
            break;


    }
}

?>