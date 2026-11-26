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
})