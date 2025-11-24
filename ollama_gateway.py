import sys
import ollama
import io 

def generar_respuesta_ollama(prompt):
    MODELO = 'halloween'
    
    try:
        response = ollama.generate(
            model = MODELO,
            prompt = prompt,
            stream = False
        )

        respuesta_ia = response['response'].strip()
        print(respuesta_ia)
    except ollama.RequestError as e:
        error_message = f"Error de Solicitud de Ollama:{e}"
        print(error_message, file=sys.stderr)
    except Exception as e:
        error_message = f"Error al conectar con Ollama o procesar la respuesta: {e}"
        print(error_message, file=sys.stderr)

if __name__ == "__main__":
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
    sys.stderr = io.TextIOWrapper(sys.stderr.buffer, encoding='utf-8')
    if len(sys.argv) > 1:
        prompt_recibido = sys.argv[1]
        generar_respuesta_ollama(prompt_recibido)
    else:
        print("Error: El script ollama_gateway.py requiere un prompt como argumento.", file=sys.stderr)