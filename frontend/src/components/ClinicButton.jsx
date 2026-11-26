import React from 'react'

function ClinicButton({ buttonLabel, buttonAction }) {
    return (
        <button onClick={buttonAction}>{buttonLabel}</button>
    )
}

export default ClinicButton
