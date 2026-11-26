import React, { useEffect, useState } from 'react'
import axios from 'axios'
import ClinicButton from './ClinicButton'

const OFFICES_URL = 'http://localhost:8082/api/offices'

function OfficesPage() {

    const [offices, setOffices] = useState([])
    const [searchTerm, setSearchTerm] = useState("")

    const inputStyle = { color: "black", backgroundColor: "white", margin: "5px", padding: "5px", border: "1px solid gray", borderRadius: "5px" }

    useEffect(() => {
        loadOffices()
    }, [])

    async function loadOffices() {
        try {
            const response = await axios.get(OFFICES_URL)
            setOffices(response.data)
        } catch (error) {
            alert("This is the error: " + (error.response ? error.response.data : error))
        }
    }

    async function deleteOffice(id) {
        if (!window.confirm("Are you sure you want to delete this office?")) {
            return
        }
        try {
            const response = await axios.delete(`${OFFICES_URL}/${id}`)
            if (response.status === 204 || response.status === 200) {
                alert("Office deleted successfully")
                setOffices(current => current.filter(office => office.id !== id))
            } else {
                alert("Office not deleted successfully.")
            }
        } catch (error) {
            alert("This is the error: " + (error.response ? error.response.data : error))
        }
    }

    const term = searchTerm.trim().toLowerCase()
    const filteredOffices = offices.filter(office =>
        office.name.toLowerCase().includes(term) ||
        String(office.officeNumber).includes(term)
    )

    return (
        <div>
            <h1>OFFICES</h1>

            <div>
                <label>Search by office name or office number:</label>
                <input type="text" value={searchTerm} style={inputStyle}
                    onChange={e => setSearchTerm(e.target.value)} />
            </div>

            <table border="1" cellPadding="8" style={{ borderCollapse: "collapse", margin: "10px auto" }}>
                <thead>
                    <tr>
                        <th>Office Name</th>
                        <th>Office Number</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    {filteredOffices.map(office => (
                        <tr key={office.id}>
                            <td>{office.name}</td>
                            <td>{office.officeNumber}</td>
                            <td>
                                <ClinicButton buttonLabel="Delete" buttonAction={() => deleteOffice(office.id)} />
                            </td>
                        </tr>
                    ))}
                </tbody>
            </table>

            {filteredOffices.length === 0 && <div>No offices found.</div>}
        </div>
    )
}

export default OfficesPage
