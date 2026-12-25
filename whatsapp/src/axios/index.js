const axios = require("axios")

const createAxios = () => {
    return axios.create({
        baseURL: process.env.TALLYO_API_URL || "http://localhost:8080",
        headers: { "X-Tallyo-Bot-Secret": process.env.BOT_API_SECRET },
    })
}

module.exports = createAxios()
