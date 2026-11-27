const inputA = document.getElementById("numA");
const inputB = document.getElementById("numB");
const selectOperacao = document.getElementById("operacao");
const btnCalculo = document.getElementById("btnCalculo");
const resultado = document.getElementById("resultado");

const API_URL = "http://localhost:8080/api/calcular";

btnCalculo.addEventListener("click", async () => {
    const a = Number(inputA.value);
    const b = Number(inputB.value);
    const operacao = selectOperacao.value;

    resultado.classList.remove("erro");

    if (inputA.value === "" || inputB.value === "" 
        || Number.isNaN(a) || Number.isNaN(b)) {
            resultado.textContent = "Digite os dois números";
            resultado.classList.add("erro");
            return;
    }

    try {
        const response = await fetch(API_URL, {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({a, b, operacao})
        });

        const data = await response.json();

        if (!response.ok) {
            resultado.textContent = data.erro || "Erro ao calcular";
            resultado.classList.add("erro");
            return;
        }

        resultado.textContent = `Resultado: ${data.resultado}`;
    } catch (err) {
        resultado.textContent = "Não foi possível conectar ao backend";
        resultado.classList.add("erro");
    }
});